package cn.daxpay.open.channel.alipay.service.payment.complaint;

import cn.daxpay.open.channel.alipay.client.AlipayChannelClient;
import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintDetailReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintFinishReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintListReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintReplyReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintUploadImageReq;
import cn.daxpay.open.channel.alipay.client.resp.AlipayComplaintItemResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayComplaintListResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayComplaintUploadImageResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/// # 支付宝投诉业务服务
///
/// 通过 [AlipayChannelClient] 调用子应用 dax-pay-channel-one 执行支付宝消费者投诉操作,
/// 请求构建、响应校验与领域同步 BO 转换在本类完成, 凭证由策略层组装传入。
///
/// 子应用返回 `DaxResult.code != 0` 视为通道调用失败, 抛 [IllegalStateException] 由调用方决定入库/提示口径。
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayComplaintService {

    /// 完结处理结果码缺省值(支付宝投诉处理要求必填, 调用方未指定时按已退款处理)
    private static final String DEFAULT_PROCESS_CODE = "REFUND";

    private final AlipayChannelClient alipayChannelClient;

    /// 拉取投诉列表(时间窗内分页聚合)并转为领域同步 BO
    ///
    /// @param credential 通道调用凭证
    /// @param startTime  时间窗起点(带时区偏移)
    /// @param endTime    时间窗终点(带时区偏移)
    /// @return 标准化投诉单列表(空列表表示窗口内无投诉)
    public List<ComplaintSyncBo> syncList(AlipaySdkCredential credential,
                                          OffsetDateTime startTime, OffsetDateTime endTime) {
        AlipayComplaintListReq req = new AlipayComplaintListReq();
        req.setStartTime(startTime);
        req.setEndTime(endTime);
        req.setCredential(credential);

        DaxResult<AlipayComplaintListResp> result = alipayChannelClient.complaintList(req);
        if (result.getCode() != 0) {
            log.error("支付宝通道投诉列表查询失败: msg={}", result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
        List<ComplaintSyncBo> list = new ArrayList<>();
        if (result.getData() != null && result.getData().getItems() != null) {
            for (AlipayComplaintItemResp item : result.getData().getItems()) {
                list.add(this.toSyncBo(item));
            }
        }
        return list;
    }

    /// 单笔回查投诉详情并转为领域同步 BO
    ///
    /// @param credential  通道调用凭证
    /// @param complaintId 投诉工单ID(支付宝投诉主键)
    /// @return 标准化投诉单, 通道侧已不存在(子应用返回空数据)时返回 null
    public ComplaintSyncBo detail(AlipaySdkCredential credential, String complaintId) {
        AlipayComplaintDetailReq req = new AlipayComplaintDetailReq();
        req.setComplaintId(complaintId);
        req.setCredential(credential);

        DaxResult<AlipayComplaintItemResp> result = alipayChannelClient.complaintDetail(req);
        if (result.getCode() != 0) {
            log.error("支付宝通道投诉单笔查询失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
        if (result.getData() == null) {
            return null;
        }
        return this.toSyncBo(result.getData());
    }

    /// 留言回复(图片凭证先经 [#uploadImage] 取得 fileUrl/fileKey 对)
    ///
    /// @param complaintId 投诉工单ID
    /// @param content     留言内容
    /// @param imageItems  附件图片列表(可空)
    /// @param credential  通道调用凭证
    public void reply(String complaintId, String content, List<AlipayComplaintReplyReq.ImageItem> imageItems,
                      AlipaySdkCredential credential) {
        AlipayComplaintReplyReq req = new AlipayComplaintReplyReq();
        req.setComplaintId(complaintId);
        req.setContent(content);
        req.setImageItems(imageItems);
        req.setCredential(credential);

        DaxResult<Void> result = alipayChannelClient.complaintReply(req);
        if (result.getCode() != 0) {
            log.error("支付宝通道投诉回复失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
    }

    /// 处理完结
    /// 说明文字经 remark 透传, 由子应用写入支付宝 `reply_content`(完结留言); 除 REFUND、SUBMIT_PROOF_NOT_CONTACTED 外必填。
    ///
    /// @param complaintId 投诉工单ID
    /// @param processCode 商家处理结果码(为空时按 [DEFAULT_PROCESS_CODE] 处理)
    /// @param remark      处理说明(子应用写入支付宝 `reply_content` 完结留言)
    /// @param credential  通道调用凭证
    public void finish(String complaintId, String processCode, String remark, AlipaySdkCredential credential) {
        AlipayComplaintFinishReq req = new AlipayComplaintFinishReq();
        req.setComplaintId(complaintId);
        req.setProcessCode(StrUtil.blankToDefault(processCode, DEFAULT_PROCESS_CODE));
        req.setRemark(remark);
        req.setCredential(credential);

        DaxResult<Void> result = alipayChannelClient.complaintFinish(req);
        if (result.getCode() != 0) {
            log.error("支付宝通道投诉完结失败: complaintId={}, msg={}", complaintId, result.getMsg());
            throw new IllegalStateException(result.getMsg());
        }
    }

    /// 上传处理凭证图片
    ///
    /// @param fileName   图片文件名(含扩展名)
    /// @param fileBase64 图片内容(Base64)
    /// @param credential 通道调用凭证
    /// @return 图片凭证令牌 `fileUrl|fileKey`(回复时由策略拆分还原)
    public String uploadImage(String fileName, String fileBase64, AlipaySdkCredential credential) {
        AlipayComplaintUploadImageReq req = new AlipayComplaintUploadImageReq();
        req.setFileName(fileName);
        req.setFileBase64(fileBase64);
        req.setCredential(credential);

        DaxResult<AlipayComplaintUploadImageResp> result = alipayChannelClient.complaintUploadImage(req);
        if (result.getCode() != 0 || result.getData() == null) {
            log.error("支付宝通道投诉图片上传失败: msg={}", result.getMsg());
            throw new IllegalStateException(StrUtil.blankToDefault(result.getMsg(), "支付宝投诉图片上传失败"));
        }
        return result.getData().getFileUrl() + "|" + result.getData().getFileKey();
    }

    /// 子应用条目 → 领域同步 BO
    ///
    /// amount 已由子应用由元转分; 用户投诉与商家处理图片均为公网 URL,
    /// 统一收敛到 [ComplaintSyncBo#imageUrls](支付宝无代理下载能力, 前端直连渲染)。
    private ComplaintSyncBo toSyncBo(AlipayComplaintItemResp item) {
        ComplaintSyncBo bo = new ComplaintSyncBo()
                .setChannelComplaintId(item.getChannelComplaintId())
                .setPlatform(ComplaintPlatformEnum.ALIPAY.getCode())
                .setOutTradeNo(item.getOutTradeNo())
                .setOutOrderNo(item.getOutOrderNo())
                .setAmount(item.getAmount())
                .setComplaintType(item.getComplaintType())
                .setComplaintReason(item.getComplaintReason())
                .setComplaintContent(item.getComplaintContent())
                .setPayerName(item.getPayerName())
                .setPayerContact(item.getPayerContact())
                .setStatus(item.getStatus())
                .setChannelStatus(item.getChannelStatus())
                .setComplaintTime(item.getComplaintTime())
                .setDeadline(item.getDeadline())
                .setFinishTime(item.getFinishTime())
                .setRawJson(JSONUtil.toJsonStr(item))
                .setUpgradeContent(item.getUpgradeContent())
                .setComplainUrl(item.getComplainUrl());
        // 商家侧处理图片 URL(子应用回传 processImgUrls, 此前遗漏映射导致图片丢失)
        if (item.getProcessImgUrls() != null) {
            bo.setImageUrls(item.getProcessImgUrls());
        }
        return bo;
    }
}
