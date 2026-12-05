package cn.daxpay.open.payment.app.admin.controller.trade;

import cn.daxpay.open.payment.app.admin.service.trade.AppAdminComplaintService;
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
import cn.daxpay.open.platform.core.annotation.OperateLog;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.enums.common.OperateLogType;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 投诉工单(运营移动端)
///
/// 运营小程序端投诉处理入口, 与 [cn.daxpay.open.payment.admin.controller.trade.ComplaintAdminController] 端点一一对应;
/// 业务编排委托 [AppAdminComplaintService]（薄壳转发 [cn.daxpay.open.payment.admin.service.trade.ComplaintAdminService]）。
@PermCode(menuCode = PermCodes.Trade.Complaint.MENU)
@Validated
@Tag(name = "投诉工单(运营移动端)")
@RestController
@RequestMapping("/app-admin/complaint")
@RequiredArgsConstructor
public class AppAdminComplaintController {

    private final AppAdminComplaintService complaintService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉单分页")
    @GetMapping("/page")
    public Result<PageResult<ComplaintResult>> page(PageParam pageParam, ComplaintQuery query) {
        return Res.ok(complaintService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉单详情")
    @GetMapping("/get-by-id")
    public Result<ComplaintResult> getById(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(complaintService.findById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "协商时间线")
    @GetMapping("/negotiation-list")
    public Result<List<ComplaintNegoResult>> negotiationList(
            @NotNull(message = "{validation.field.id.notNull}") Long complaintId) {
        return Res.ok(complaintService.negotiationList(complaintId));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉回调记录")
    @GetMapping("/notify-record/list")
    public Result<List<ComplaintNotifyRecordResult>> notifyRecordList(
            @NotNull(message = "{validation.field.id.notNull}") Long complaintId) {
        return Res.ok(complaintService.notifyRecordList(complaintId));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "回复投诉留言", businessType = OperateLogType.UPDATE, saveParam = true,
            fullMaskKeys = {"content", "imageTokens"})
    @Operation(summary = "回复留言(平台代商户)")
    @PostMapping("/reply")
    public Result<Void> reply(@Valid @RequestBody ComplaintReplyParam param) {
        complaintService.reply(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "完结投诉", businessType = OperateLogType.UPDATE, saveParam = true)
    @Operation(summary = "反馈完结")
    @PostMapping("/finish")
    public Result<Void> finish(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        complaintService.finish(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "完结投诉(带处理结果)", businessType = OperateLogType.UPDATE, saveParam = true)
    @Operation(summary = "反馈完结(带处理结果)", description = "支付宝 RiskGO 必填结果码, 部分结果码必须填写处理说明")
    @PostMapping("/finish-with-result")
    public Result<Void> finishWithResult(@Valid @RequestBody ComplaintFinishResultParam param) {
        complaintService.finishWithResult(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "上传处理凭证图片")
    @PostMapping("/upload-image")
    public Result<String> uploadImage(@Valid @RequestBody ComplaintUploadImageParam param) {
        return Res.ok(complaintService.uploadImage(param));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "用户投诉图片代理下载", description = "mediaId 为用户图片资源标识(微信为临时URL)")
    @GetMapping(value = "/image", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public byte[] downloadImage(@NotNull(message = "{validation.field.id.notNull}") Long complaintId,
                                @NotBlank(message = "{validation.field.mediaId.notBlank}") String mediaId) {
        return complaintService.downloadImage(complaintId, mediaId);
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "手动触发投诉同步", businessType = OperateLogType.OTHER, saveParam = true)
    @Operation(summary = "手动触发投诉同步", description = "可传商户/通道/产品过滤, 同步建任务返回任务ID后异步执行")
    @PostMapping("/sync-now")
    public Result<Long> syncNow(@RequestBody(required = false) ComplaintSyncParam param) {
        return Res.ok(complaintService.syncNow(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "单笔同步投诉", businessType = OperateLogType.OTHER, saveParam = true)
    @Operation(summary = "单笔同步刷新", description = "按投诉单回查通道并落库, 同步执行, 返回刷新后的详情")
    @PostMapping("/sync-one")
    public Result<ComplaintResult> syncOne(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(complaintService.syncOne(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉同步任务分页")
    @GetMapping("/sync-task/page")
    public Result<PageResult<ComplaintSyncTaskResult>> syncTaskPage(PageParam pageParam,
                                                                  ComplaintSyncTaskQuery query) {
        return Res.ok(complaintService.syncTaskPage(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉同步任务详情")
    @GetMapping("/sync-task/get")
    public Result<ComplaintSyncTaskResult> syncTaskGet(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(complaintService.findSyncTaskById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉同步任务明细")
    @GetMapping("/sync-record/list")
    public Result<List<ComplaintSyncRecordResult>> syncRecordList(
            @NotNull(message = "{validation.field.id.notNull}") Long taskId) {
        return Res.ok(complaintService.listSyncRecords(taskId));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "重试投诉同步明细", description = "按明细的商户/通道/产品新建手动任务并异步执行")
    @PostMapping("/sync-record/retry")
    public Result<Long> syncRecordRetry(
            @NotNull(message = "{validation.field.id.notNull}") Long recordId) {
        return Res.ok(complaintService.retrySyncRecord(recordId));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉同步候选渠道商户")
    @GetMapping("/sync-candidates")
    public Result<List<ComplaintSyncCandidateResult>> syncCandidates() {
        return Res.ok(complaintService.listSyncCandidates());
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉与异常待办汇总")
    @GetMapping("/todo-summary")
    public Result<ComplaintTodoSummaryResult> todoSummary() {
        return Res.ok(complaintService.todoSummary());
    }
}
