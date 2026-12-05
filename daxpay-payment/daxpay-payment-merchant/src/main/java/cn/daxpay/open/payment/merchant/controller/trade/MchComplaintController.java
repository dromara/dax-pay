package cn.daxpay.open.payment.merchant.controller.trade;

import cn.daxpay.open.payment.merchant.service.trade.MchComplaintService;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintFinishResultParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintReplyParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintUploadImageParam;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNegoResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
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

/// # 投诉工单(商户端)
///
/// 本商户投诉单查询与自助处理(回复/完结/凭证图片上传与代理下载);
/// 批量投诉同步为全局定时任务(运营端可手动触发), 商户端仅提供详情页单笔同步刷新。
@PermCode(menuCode = PermCodes.Trade.Complaint.MENU)
@Validated
@Tag(name = "投诉工单(商户端)")
@RestController
@RequestMapping("/mch/complaint")
@RequiredArgsConstructor
public class MchComplaintController {

    private final MchComplaintService mchComplaintService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉单分页")
    @GetMapping("/page")
    public Result<PageResult<ComplaintResult>> page(PageParam pageParam, ComplaintQuery query) {
        return Res.ok(mchComplaintService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "投诉单详情")
    @GetMapping("/get-by-id")
    public Result<ComplaintResult> getById(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(mchComplaintService.findById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "待办汇总")
    @GetMapping("/todo-summary")
    public Result<ComplaintTodoSummaryResult> todoSummary() {
        return Res.ok(mchComplaintService.todoSummary());
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "协商时间线")
    @GetMapping("/negotiation-list")
    public Result<List<ComplaintNegoResult>> negotiationList(
            @NotNull(message = "{validation.field.id.notNull}") Long complaintId) {
        return Res.ok(mchComplaintService.negotiationList(complaintId));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "回复投诉留言", businessType = OperateLogType.UPDATE, saveParam = true,
            fullMaskKeys = {"content", "imageTokens"})
    @Operation(summary = "回复留言")
    @PostMapping("/reply")
    public Result<Void> reply(@Valid @RequestBody ComplaintReplyParam param) {
        mchComplaintService.reply(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "完结投诉", businessType = OperateLogType.UPDATE, saveParam = true)
    @Operation(summary = "反馈完结")
    @PostMapping("/finish")
    public Result<Void> finish(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        mchComplaintService.finish(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "完结投诉(带处理结果)", businessType = OperateLogType.UPDATE, saveParam = true)
    @Operation(summary = "反馈完结(带处理结果)", description = "支付宝 RiskGO 必填结果码, 部分结果码必须填写处理说明")
    @PostMapping("/finish-with-result")
    public Result<Void> finishWithResult(@Valid @RequestBody ComplaintFinishResultParam param) {
        mchComplaintService.finishWithResult(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @OperateLog(title = "单笔同步投诉", businessType = OperateLogType.OTHER, saveParam = true)
    @Operation(summary = "单笔同步刷新", description = "按投诉单回查通道并落库, 同步执行, 返回刷新后的详情")
    @PostMapping("/sync-one")
    public Result<ComplaintResult> syncOne(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(mchComplaintService.syncOne(id));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "上传处理凭证图片")
    @PostMapping("/upload-image")
    public Result<String> uploadImage(@Valid @RequestBody ComplaintUploadImageParam param) {
        return Res.ok(mchComplaintService.uploadImage(param));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "用户投诉图片代理下载", description = "mediaId 为用户图片资源标识(微信为临时URL)")
    @GetMapping(value = "/image", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public byte[] downloadImage(@NotNull(message = "{validation.field.id.notNull}") Long complaintId,
                                @NotBlank(message = "{validation.field.mediaId.notBlank}") String mediaId) {
        return mchComplaintService.downloadImage(complaintId, mediaId);
    }
}
