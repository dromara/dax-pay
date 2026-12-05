package cn.daxpay.open.channel.wechat.service.payment.complaint;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintDetailReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintDownloadImageReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintFinishReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintListReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintReplyReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintUploadImageReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintImageResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintItemResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintListResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintNegoItemResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintNegoSyncBo;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintApiScopeEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintRateLimitException;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/// # 微信投诉业务服务
///
/// 通过 [WechatChannelClient] 调用子应用 dax-pay-channel-one 执行微信商户投诉 v2 操作,
/// 请求构建、响应校验与领域同步 BO 转换在本类完成, 凭证由策略层组装传入。
///
/// 子应用返回 `DaxResult.code != 0` 视为通道调用失败, 抛 [IllegalStateException] 由调用方决定入库/提示口径。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatComplaintService {

    /// 子应用限流错误码(与 channel-one 的 ChannelErrorCode#RATE_LIMITED 跨应用约定一致)
    private static final int CHANNEL_RATE_LIMITED = 10010;

    /// 微信投诉完结时限默认小时数(运营规则: 3 天内完结; 平台配置可按通道覆盖)
    private static final int DEFAULT_FINISH_HOURS = 72;

    private final WechatChannelClient wechatChannelClient;

    private final PlatformConfigProperties platformConfigProperties;

    /// 拉取投诉列表(时间窗内分页聚合, 含协商历史)并转为领域同步 BO
    ///
    /// @param credential 通道调用凭证
    /// @param startTime  时间窗起点(带时区偏移)
    /// @param endTime    时间窗终点(带时区偏移)
    /// @param withNegos  是否逐单拉取协商历史(定时轮询传 false 降低调用量)
    /// @return 标准化投诉单列表(空列表表示窗口内无投诉)
    public List<ComplaintSyncBo> syncList(WechatSdkCredential credential,
                                          OffsetDateTime startTime, OffsetDateTime endTime,
                                          boolean withNegos) {
        WechatComplaintListReq req = new WechatComplaintListReq();
        req.setStartTime(startTime);
        req.setEndTime(endTime);
        req.setWithNegos(withNegos);
        req.setCredential(credential);

        DaxResult<WechatComplaintListResp> result = wechatChannelClient.complaintList(req);
        this.throwIfRateLimited(result, ComplaintApiScopeEnum.LIST);
        if (result.getCode() != 0) {
            log.error("微信通道投诉列表查询失败: msg={}", result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
        List<ComplaintSyncBo> list = new ArrayList<>();
        if (result.getData() != null && result.getData().getItems() != null) {
            for (WechatComplaintItemResp item : result.getData().getItems()) {
                list.add(this.toSyncBo(item));
            }
        }
        return list;
    }

    /// 按通道投诉单号回查单笔投诉(含协商历史)并转为领域同步 BO
    ///
    /// @param credential    通道调用凭证
    /// @param complaintId   投诉单号(complaint_id)
    /// @return 标准化投诉单, 子应用未返回数据时为 null
    public ComplaintSyncBo detail(WechatSdkCredential credential, String complaintId) {
        WechatComplaintDetailReq req = new WechatComplaintDetailReq();
        req.setCredential(credential);
        req.setComplaintId(complaintId);

        DaxResult<WechatComplaintItemResp> result = wechatChannelClient.complaintDetail(req);
        this.throwIfRateLimited(result, ComplaintApiScopeEnum.DETAIL);
        if (result.getCode() != 0) {
            log.error("微信通道投诉详情查询失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
        if (result.getData() == null) {
            return null;
        }
        return this.toSyncBo(result.getData());
    }

    /// 留言回复(图片凭证先经 [#uploadImage] 取得 mediaId)
    ///
    /// @param complaintId   投诉单号(complaint_id)
    /// @param content       回复内容
    /// @param imageMediaIds 回复图片 media_id 列表(可空)
    /// @param credential    通道调用凭证
    public void reply(String complaintId, String content, List<String> imageMediaIds,
                      WechatSdkCredential credential) {
        WechatComplaintReplyReq req = new WechatComplaintReplyReq();
        req.setComplaintId(complaintId);
        req.setContent(content);
        req.setImageMediaIds(imageMediaIds);
        req.setCredential(credential);

        DaxResult<Void> result = wechatChannelClient.complaintReply(req);
        this.throwIfRateLimited(result, ComplaintApiScopeEnum.FEEDBACK);
        if (result.getCode() != 0) {
            log.error("微信通道投诉回复失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
    }

    /// 反馈处理完成(完结投诉单)
    ///
    /// @param complaintId 投诉单号(complaint_id)
    /// @param credential  通道调用凭证
    public void finish(String complaintId, WechatSdkCredential credential) {
        WechatComplaintFinishReq req = new WechatComplaintFinishReq();
        req.setComplaintId(complaintId);
        req.setCredential(credential);

        DaxResult<Void> result = wechatChannelClient.complaintFinish(req);
        this.throwIfRateLimited(result, ComplaintApiScopeEnum.FEEDBACK);
        if (result.getCode() != 0) {
            log.error("微信通道投诉完结失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
    }

    /// 上传处理凭证图片
    ///
    /// @param fileName   图片文件名(含扩展名)
    /// @param fileBase64 图片内容(Base64)
    /// @param credential 通道调用凭证
    /// @return 图片 media_id(回复时引用)
    public String uploadImage(String fileName, String fileBase64, WechatSdkCredential credential) {
        WechatComplaintUploadImageReq req = new WechatComplaintUploadImageReq();
        req.setFileName(fileName);
        req.setFileBase64(fileBase64);
        req.setCredential(credential);

        DaxResult<WechatComplaintImageResp> result = wechatChannelClient.complaintUploadImage(req);
        this.throwIfRateLimited(result, ComplaintApiScopeEnum.DETAIL);
        if (result.getCode() != 0 || result.getData() == null) {
            log.error("微信通道投诉图片上传失败: msg={}", result.getMsg());
            throw new IllegalStateException(StrUtil.blankToDefault(result.getMsg(), "微信投诉图片上传失败"));
        }
        return result.getData().getMediaId();
    }

    /// 代理下载用户投诉图片(临时 mediaUrl, 前端不可直连微信)
    ///
    /// @param mediaUrl   投诉图片资源 URL
    /// @param credential 通道调用凭证
    /// @return 图片字节流
    public byte[] downloadImage(String mediaUrl, WechatSdkCredential credential) {
        WechatComplaintDownloadImageReq req = new WechatComplaintDownloadImageReq();
        req.setMediaUrl(mediaUrl);
        req.setCredential(credential);

        DaxResult<WechatComplaintImageResp> result = wechatChannelClient.complaintDownloadImage(req);
        this.throwIfRateLimited(result, ComplaintApiScopeEnum.DETAIL);
        if (result.getCode() != 0 || result.getData() == null) {
            log.error("微信通道投诉图片下载失败: msg={}", result.getMsg());
            throw new IllegalStateException(StrUtil.blankToDefault(result.getMsg(), "微信投诉图片下载失败"));
        }
        return Base64.getDecoder().decode(result.getData().getFileBase64());
    }

    /// 子应用返回限流错误码时抛 [ComplaintRateLimitException]
    ///
    /// 同步编排据此按接口范围写 Redis 冷却并做指数退避; 运营端动作直接返回友好提示。
    private void throwIfRateLimited(DaxResult<?> result, ComplaintApiScopeEnum scope) {
        if (result != null && result.getCode() == CHANNEL_RATE_LIMITED) {
            throw new ComplaintRateLimitException(scope);
        }
    }

    /// 子应用条目 → 领域同步 BO(含协商历史增量)
    private ComplaintSyncBo toSyncBo(WechatComplaintItemResp item) {
        ComplaintSyncBo bo = new ComplaintSyncBo()
                .setChannelComplaintId(item.getChannelComplaintId())
                .setPlatform(ComplaintPlatformEnum.WECHAT.getCode())
                .setOutTradeNo(item.getOutTradeNo())
                .setOutOrderNo(item.getOutOrderNo())
                .setAmount(item.getAmount())
                .setComplaintType(item.getComplaintType())
                .setComplaintReason(item.getComplaintReason())
                .setComplaintContent(item.getComplaintContent())
                .setPayerContact(item.getPayerContact())
                .setStatus(item.getStatus())
                .setChannelStatus(item.getChannelStatus())
                .setComplaintTime(item.getComplaintTime())
                .setRawJson(JSONUtil.toJsonStr(item));
        // 用户投诉图片(微信临时 URL, 查看时经代理拉取)
        if (item.getImageUrls() != null) {
            bo.setImageUrls(item.getImageUrls());
        }
        // 微信接口不返回投诉时限: 按平台配置/通道默认完结时限回填截止时间,
        // 首响截止由平台时效引擎按策略声明的首响时限推导
        if (item.getComplaintTime() != null) {
            int finishHours = platformConfigProperties.getComplaintFinishHours()
                    .getOrDefault(ComplaintPlatformEnum.WECHAT.getCode(), DEFAULT_FINISH_HOURS);
            bo.setDeadline(item.getComplaintTime().plusHours(finishHours));
        }
        // 协商历史(方向已由子应用映射为 user/merchant)
        if (item.getNegos() != null) {
            for (WechatComplaintNegoItemResp nego : item.getNegos()) {
                ComplaintNegoSyncBo negoBo = new ComplaintNegoSyncBo()
                        .setChannelNegoId(nego.getChannelNegoId())
                        .setDirection(nego.getDirection())
                        .setContent(nego.getContent())
                        .setNegoTime(nego.getNegoTime());
                if (nego.getImageUrls() != null) {
                    negoBo.setImageUrls(nego.getImageUrls());
                }
                bo.getNegos().add(negoBo);
            }
        }
        return bo;
    }
}
