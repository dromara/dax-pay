package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintFinishResultParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintReplyParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintUploadImageParam;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNegoResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintTodoSummaryResult;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintService;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/// # 投诉工单服务(商户端)
///
/// 本商户投诉单查询与自助处理。租户由 TenantLine 自动隔离, 全部入口再做显式归属断言双保险
/// (跨租户访问按不存在拒绝)。
@Service
@RequiredArgsConstructor
public class MchComplaintService {

    private final ComplaintService complaintService;
    private final PaymentContext paymentContext;

    /// 分页(强制当前商户)
    public PageResult<ComplaintResult> page(PageParam pageParam, ComplaintQuery query) {
        query.setMchNo(requireMchNo());
        return complaintService.page(pageParam, query);
    }

    /// 详情(防御性归属校验)
    public ComplaintResult findById(Long id) {
        requireOwnedComplaint(id);
        return complaintService.findById(id);
    }

    /// 工作台待办汇总(本商户)
    public ComplaintTodoSummaryResult todoSummary() {
        return complaintService.todoSummary();
    }

    /// 协商时间线
    public List<ComplaintNegoResult> negotiationList(Long complaintId) {
        requireOwnedComplaint(complaintId);
        return complaintService.negotiationList(complaintId);
    }

    /// 回复留言(记录操作人)
    public void reply(ComplaintReplyParam param) {
        requireOwnedComplaint(param.getId());
        complaintService.reply(param.getId(), param.getContent(), param.getImageTokens());
    }

    /// 反馈完结
    public void finish(Long id) {
        requireOwnedComplaint(id);
        complaintService.finish(id);
    }

    /// 反馈完结(带处理结果, 支付宝 RiskGO 结果码与说明)
    public void finishWithResult(ComplaintFinishResultParam param) {
        requireOwnedComplaint(param.getId());
        complaintService.finish(param.getId(), param.getResultCode(), param.getContent());
    }

    /// 上传处理凭证图片, 返回通道侧凭证 ID
    public String uploadImage(ComplaintUploadImageParam param) {
        requireOwnedComplaint(param.getComplaintId());
        return complaintService.uploadImage(param.getComplaintId(), param.getFileName(), param.getFileBase64());
    }

    /// 用户投诉图片代理下载
    public byte[] downloadImage(Long complaintId, String mediaId) {
        requireOwnedComplaint(complaintId);
        return complaintService.downloadImage(complaintId, mediaId);
    }

    /// 单笔同步刷新(详情页手动触发): 归属断言后回查通道并返回刷新后的详情
    public ComplaintResult syncOne(Long id) {
        requireOwnedComplaint(id);
        return complaintService.syncOneById(id);
    }

    /// 加载并断言归属当前商户(防御性双保险, 跨租户按不存在拒绝)
    private PayComplaint requireOwnedComplaint(Long id) {
        PayComplaint complaint = complaintService.findByIdEntity(id);
        if (!Objects.equals(complaint.getMchNo(), requireMchNo())) {
            // 投诉单不存在
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.notFound");
        }
        return complaint;
    }

    /// 解析并强制写入当前商户号
    private String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 商户: 数据错误未发现商户号
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.merchant.dataErrorNoMchNo");
        }
        return mchNo;
    }
}
