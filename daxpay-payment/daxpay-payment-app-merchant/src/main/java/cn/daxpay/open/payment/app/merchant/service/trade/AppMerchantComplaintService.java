package cn.daxpay.open.payment.app.merchant.service.trade;

import cn.daxpay.open.payment.merchant.service.trade.MchComplaintService;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintFinishResultParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintReplyParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintUploadImageParam;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNegoResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintTodoSummaryResult;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 商户移动端-投诉工单服务
///
/// 薄壳转发至 [MchComplaintService], 仅做端侧入口隔离, 不承载业务逻辑。
@Service
@RequiredArgsConstructor
public class AppMerchantComplaintService {

    private final MchComplaintService mchComplaintService;

    /// 分页查询
    public PageResult<ComplaintResult> page(PageParam pageParam, ComplaintQuery query) {
        return mchComplaintService.page(pageParam, query);
    }

    /// 详情查询
    public ComplaintResult findById(Long id) {
        return mchComplaintService.findById(id);
    }

    /// 工作台待办汇总
    public ComplaintTodoSummaryResult todoSummary() {
        return mchComplaintService.todoSummary();
    }

    /// 协商时间线
    public List<ComplaintNegoResult> negotiationList(Long complaintId) {
        return mchComplaintService.negotiationList(complaintId);
    }

    /// 回复留言
    public void reply(ComplaintReplyParam param) {
        mchComplaintService.reply(param);
    }

    /// 反馈完结
    public void finish(Long id) {
        mchComplaintService.finish(id);
    }

    /// 反馈完结(带处理结果, 支付宝 RiskGO 结果码与说明)
    public void finishWithResult(ComplaintFinishResultParam param) {
        mchComplaintService.finishWithResult(param);
    }

    /// 单笔同步刷新(详情页手动触发)
    public ComplaintResult syncOne(Long id) {
        return mchComplaintService.syncOne(id);
    }

    /// 上传处理凭证图片, 返回通道侧凭证 ID
    public String uploadImage(ComplaintUploadImageParam param) {
        return mchComplaintService.uploadImage(param);
    }

    /// 用户投诉图片代理下载
    public byte[] downloadImage(Long complaintId, String mediaId) {
        return mchComplaintService.downloadImage(complaintId, mediaId);
    }
}
