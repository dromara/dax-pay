package cn.daxpay.open.payment.app.admin.service.trade;

import cn.daxpay.open.payment.admin.service.trade.ComplaintAdminService;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintFinishResultParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintReplyParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintSyncParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintSyncTaskQuery;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintUploadImageParam;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNegoResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNotifyRecordResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncCandidateResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncRecordResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncTaskResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintTodoSummaryResult;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 运营移动端-投诉工单服务
///
/// 薄壳转发至 [ComplaintAdminService], 仅做端侧入口隔离, 不承载业务逻辑。
@Service
@RequiredArgsConstructor
public class AppAdminComplaintService {

    private final ComplaintAdminService complaintAdminService;

    /// 分页查询
    public PageResult<ComplaintResult> page(PageParam pageParam, ComplaintQuery query) {
        return complaintAdminService.page(pageParam, query);
    }

    /// 详情查询
    public ComplaintResult findById(Long id) {
        return complaintAdminService.findById(id);
    }

    /// 工作台待办汇总
    public ComplaintTodoSummaryResult todoSummary() {
        return complaintAdminService.todoSummary();
    }

    /// 协商时间线
    public List<ComplaintNegoResult> negotiationList(Long complaintId) {
        return complaintAdminService.negotiationList(complaintId);
    }

    /// 投诉回调记录
    public List<ComplaintNotifyRecordResult> notifyRecordList(Long complaintId) {
        return complaintAdminService.notifyRecordList(complaintId);
    }

    /// 回复留言(平台代商户)
    public void reply(ComplaintReplyParam param) {
        complaintAdminService.reply(param);
    }

    /// 反馈完结
    public void finish(Long id) {
        complaintAdminService.finish(id);
    }

    /// 反馈完结(带处理结果, 支付宝 RiskGO 结果码与说明)
    public void finishWithResult(ComplaintFinishResultParam param) {
        complaintAdminService.finishWithResult(param);
    }

    /// 单笔同步刷新(详情页手动触发)
    public ComplaintResult syncOne(Long id) {
        return complaintAdminService.syncOne(id);
    }

    /// 上传处理凭证图片, 返回通道侧凭证 ID
    public String uploadImage(ComplaintUploadImageParam param) {
        return complaintAdminService.uploadImage(param);
    }

    /// 用户投诉图片代理下载
    public byte[] downloadImage(Long complaintId, String mediaId) {
        return complaintAdminService.downloadImage(complaintId, mediaId);
    }

    /// 手动触发投诉同步, 返回任务ID
    public Long syncNow(ComplaintSyncParam param) {
        return complaintAdminService.syncNow(param);
    }

    /// 同步任务分页
    public PageResult<ComplaintSyncTaskResult> syncTaskPage(PageParam pageParam, ComplaintSyncTaskQuery query) {
        return complaintAdminService.syncTaskPage(pageParam, query);
    }

    /// 同步任务详情
    public ComplaintSyncTaskResult findSyncTaskById(Long id) {
        return complaintAdminService.findSyncTaskById(id);
    }

    /// 同步任务明细列表
    public List<ComplaintSyncRecordResult> listSyncRecords(Long taskId) {
        return complaintAdminService.listSyncRecords(taskId);
    }

    /// 按失败明细重试, 返回新任务ID
    public Long retrySyncRecord(Long recordId) {
        return complaintAdminService.retrySyncRecord(recordId);
    }

    /// 手动触发的渠道商户下拉候选
    public List<ComplaintSyncCandidateResult> listSyncCandidates() {
        return complaintAdminService.listSyncCandidates();
    }
}
