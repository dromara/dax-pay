package cn.daxpay.open.channel.douyin.service.payment.complaint;

import cn.daxpay.open.channel.douyin.client.DouyinChannelClient;
import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintDetailReq;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintDownloadImageReq;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintFinishReq;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintListReq;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintReplyReq;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintUploadImageReq;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintDownloadImageResp;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintItemResp;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintListResp;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintUploadImageResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintNegoSyncBo;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.platform.core.util.DateTimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/// # 抖音投诉业务服务
///
/// 通过 [DouyinChannelClient] 调用子应用 dax-pay-channel-one 执行抖音消费者投诉操作,
/// 请求构建、结果转换在本类完成, 凭证由策略层组装传入。
/// 抖音投诉列表按日期窗查询(beginDate/endDate 取时间窗的东八区墙钟日期), 状态与类型已由子应用标准化。
@Slf4j
@Service
@RequiredArgsConstructor
public class DouyinComplaintService {

    private final DouyinChannelClient douyinChannelClient;

    /// 拉取投诉列表(日期窗)并转为领域同步 BO
    ///
    /// @param credential 通道调用凭证
    /// @param startTime  时间窗起点(带时区偏移)
    /// @param endTime    时间窗终点(带时区偏移)
    /// @return 标准化投诉单列表(空列表表示窗口内无投诉)
    public List<ComplaintSyncBo> syncList(DouyinSdkCredential credential,
                                          OffsetDateTime startTime, OffsetDateTime endTime) {
        DouyinComplaintListReq req = new DouyinComplaintListReq();
        // 抖音 complaint/list 按天查询, 时间窗先换算到东八区墙钟再取日期
        req.setBeginDate(startTime.atZoneSameInstant(DateTimeUtil.ZONE_CST).toLocalDate().toString());
        req.setEndDate(endTime.atZoneSameInstant(DateTimeUtil.ZONE_CST).toLocalDate().toString());
        req.setCredential(credential);
        DaxResult<DouyinComplaintListResp> result = douyinChannelClient.complaintList(req);
        if (result.getCode() != 0) {
            log.error("抖音通道投诉列表查询失败: msg={}", result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
        List<ComplaintSyncBo> list = new ArrayList<>();
        if (result.getData() != null && result.getData().getItems() != null) {
            for (DouyinComplaintItemResp item : result.getData().getItems()) {
                list.add(toSyncBo(item));
            }
        }
        return list;
    }

    /// 单笔回查投诉详情并转为领域同步 BO
    ///
    /// 统一单笔回查能力(未完结单刷新/详情页同步刷新)的通道执行, 含协商历史;
    /// 通道侧无数据(投诉单已不存在)时返回 null, 由内核按「未落库」跳过而不视为失败。
    ///
    /// @param credential  通道调用凭证
    /// @param complaintId 抖音投诉工单ID
    /// @return 标准化投诉单, 通道侧无数据时为 null
    public ComplaintSyncBo detail(DouyinSdkCredential credential, String complaintId) {
        DouyinComplaintDetailReq req = new DouyinComplaintDetailReq();
        req.setComplaintId(complaintId);
        req.setCredential(credential);
        DaxResult<DouyinComplaintItemResp> result = douyinChannelClient.complaintDetail(req);
        if (result.getCode() != 0) {
            log.error("抖音通道投诉详情查询失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(StrUtil.blankToDefault(result.getMsg(), "complaint detail failed"));
        }
        if (result.getData() == null) {
            return null;
        }
        return toSyncBo(result.getData());
    }

    /// 查询单条投诉详情(供投诉回调刷新快照; 通道侧无数据同样视为失败, 交由抖音重试)
    public ComplaintSyncBo fetchOne(DouyinSdkCredential credential, String complaintId) {
        ComplaintSyncBo bo = this.detail(credential, complaintId);
        if (bo == null) {
            log.error("抖音通道投诉详情查询失败: complaintId={}, 通道侧未返回数据", complaintId);
            throw new IllegalStateException("complaint detail failed");
        }
        return bo;
    }

    /// 留言回复(图片凭证为上传返回的 media_id)
    public void reply(String complaintId, String content, List<String> imageMediaIds,
                      DouyinSdkCredential credential) {
        DouyinComplaintReplyReq req = new DouyinComplaintReplyReq();
        req.setComplaintId(complaintId);
        req.setContent(content);
        req.setImageMediaIds(imageMediaIds);
        req.setCredential(credential);
        DaxResult<Void> result = douyinChannelClient.complaintReply(req);
        if (result.getCode() != 0) {
            log.error("抖音通道投诉回复失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
    }

    /// 反馈处理完成
    public void finish(String complaintId, String desc, DouyinSdkCredential credential) {
        DouyinComplaintFinishReq req = new DouyinComplaintFinishReq();
        req.setComplaintId(complaintId);
        req.setDesc(desc);
        req.setCredential(credential);
        DaxResult<Void> result = douyinChannelClient.complaintFinish(req);
        if (result.getCode() != 0) {
            log.error("抖音通道投诉完结失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
    }

    /// 凭证图片上传, 返回 media_id
    public String uploadImage(String fileName, String fileBase64, DouyinSdkCredential credential) {
        DouyinComplaintUploadImageReq req = new DouyinComplaintUploadImageReq();
        req.setFileName(fileName);
        req.setFileBase64(fileBase64);
        req.setCredential(credential);
        DaxResult<DouyinComplaintUploadImageResp> result = douyinChannelClient.complaintUploadImage(req);
        if (result.getCode() != 0 || result.getData() == null) {
            log.error("抖音通道投诉图片上传失败: msg={}", result.getMsg());
            throw new IllegalStateException(StrUtil.blankToDefault(result.getMsg(), "upload failed"));
        }
        return result.getData().getMediaId();
    }

    /// 用户投诉图片代理下载, 返回图片字节
    public byte[] downloadImage(String complaintId, String mediaId, DouyinSdkCredential credential) {
        DouyinComplaintDownloadImageReq req = new DouyinComplaintDownloadImageReq();
        req.setComplaintId(complaintId);
        req.setMediaId(mediaId);
        req.setCredential(credential);
        DaxResult<DouyinComplaintDownloadImageResp> result = douyinChannelClient.complaintDownloadImage(req);
        if (result.getCode() != 0 || result.getData() == null) {
            log.error("抖音通道投诉图片下载失败: complaintId={}, mediaId={}, msg={}",
                    complaintId, mediaId, result.getMsg());
            throw new IllegalStateException(StrUtil.blankToDefault(result.getMsg(), "download failed"));
        }
        return Base64.getDecoder().decode(result.getData().getFileBase64());
    }

    /// 子应用条目 → 领域同步 BO(状态/类型已由子应用标准化, 此处只做字段映射)
    ///
    /// 用户投诉图片以 media_id 落库 imageUrls(下载代理用 media_id, 不是 URL),
    /// 附件 URL 仅随 rawJson 留档; 抖音无投诉人姓名, payerName 不设置。
    private ComplaintSyncBo toSyncBo(DouyinComplaintItemResp item) {
        ComplaintSyncBo bo = new ComplaintSyncBo()
                .setChannelComplaintId(item.getChannelComplaintId())
                .setPlatform(ComplaintPlatformEnum.DOUYIN.getCode())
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
        if (item.getImageMediaIds() != null) {
            bo.setImageUrls(item.getImageMediaIds());
        }
        if (item.getNegos() != null) {
            for (DouyinComplaintItemResp.NegoItem nego : item.getNegos()) {
                bo.getNegos().add(new ComplaintNegoSyncBo()
                        .setChannelNegoId(nego.getChannelNegoId())
                        .setDirection(nego.getDirection())
                        .setContent(nego.getContent())
                        .setNegoTime(nego.getNegoTime()));
            }
        }
        return bo;
    }
}
