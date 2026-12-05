package cn.daxpay.open.payment.admin.service.trade;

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
import cn.daxpay.open.payment.trade.complaint.service.ComplaintService;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintSyncService;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 投诉工单管理服务(运营端)
///
/// 运营端全量管理与代商户处理(回复/完结), 通道执行统一经投诉领域服务路由;
/// 操作人身份由领域服务从登录会话解析留痕。
///
/// 同步台账: 手动触发与按明细重试只建任务(毫秒级返回任务ID), 执行走异步线程,
/// 运营端按任务ID轮询任务/明细表查看进度与失败原因。
@Service
@RequiredArgsConstructor
public class ComplaintAdminService {

    private final ComplaintService complaintService;
    private final ComplaintSyncService complaintSyncService;

    /// 分页
    public PageResult<ComplaintResult> page(PageParam pageParam, ComplaintQuery query) {
        return complaintService.page(pageParam, query);
    }

    /// 详情
    public ComplaintResult findById(Long id) {
        return complaintService.findById(id);
    }

    /// 工作台待办汇总(跨商户)
    public ComplaintTodoSummaryResult todoSummary() {
        return complaintService.todoSummaryNotTenant();
    }

    /// 投诉回调记录
    public List<ComplaintNotifyRecordResult> notifyRecordList(Long complaintId) {
        return complaintService.notifyRecordList(complaintId);
    }

    /// 协商时间线
    public List<ComplaintNegoResult> negotiationList(Long complaintId) {
        return complaintService.negotiationList(complaintId);
    }

    /// 回复留言(平台代商户)
    public void reply(ComplaintReplyParam param) {
        complaintService.reply(param.getId(), param.getContent(), param.getImageTokens());
    }

    /// 反馈完结
    public void finish(Long id) {
        complaintService.finish(id);
    }

    /// 反馈完结(带处理结果, 支付宝 RiskGO 结果码与说明)
    public void finishWithResult(ComplaintFinishResultParam param) {
        complaintService.finish(param.getId(), param.getResultCode(), param.getContent());
    }

    /// 上传处理凭证图片, 返回通道侧凭证 ID
    public String uploadImage(ComplaintUploadImageParam param) {
        return complaintService.uploadImage(param.getComplaintId(), param.getFileName(), param.getFileBase64());
    }

    /// 用户投诉图片代理下载
    public byte[] downloadImage(Long complaintId, String mediaId) {
        return complaintService.downloadImage(complaintId, mediaId);
    }

    /// 手动触发投诉同步: 建任务返回ID后异步执行(不等待拉取结果)
    public Long syncNow(ComplaintSyncParam param) {
        Long taskId = complaintSyncService.createManualTask(param, currentOperatorName());
        complaintSyncService.executeAsync(taskId);
        return taskId;
    }

    /// 单笔同步刷新(详情页手动触发): 同步回查通道并返回刷新后的详情
    public ComplaintResult syncOne(Long id) {
        return complaintService.syncOneById(id);
    }

    /// 同步任务分页
    public PageResult<ComplaintSyncTaskResult> syncTaskPage(PageParam pageParam, ComplaintSyncTaskQuery query) {
        return complaintSyncService.page(pageParam, query);
    }

    /// 同步任务详情
    public ComplaintSyncTaskResult findSyncTaskById(Long id) {
        return complaintSyncService.findTaskById(id);
    }

    /// 同步任务明细列表
    public List<ComplaintSyncRecordResult> listSyncRecords(Long taskId) {
        return complaintSyncService.listRecords(taskId);
    }

    /// 按失败明细重试: 新建手动任务并异步执行
    public Long retrySyncRecord(Long recordId) {
        Long taskId = complaintSyncService.createRetryTask(recordId, currentOperatorName());
        complaintSyncService.executeAsync(taskId);
        return taskId;
    }

    /// 手动触发的渠道商户下拉候选
    public List<ComplaintSyncCandidateResult> listSyncCandidates() {
        return complaintSyncService.listCandidates();
    }

    /// 当前登录用户名(无会话时为 null, 定时任务不在本端触发)
    private String currentOperatorName() {
        return SecurityUtil.getCurrentUser().map(UserDetail::getName).orElse(null);
    }
}
