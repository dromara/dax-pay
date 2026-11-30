package cn.daxpay.open.payment.app.merchant.controller.trade;

import cn.daxpay.open.payment.app.merchant.service.trade.AppMerchantComplaintService;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintReplyParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintUploadImageParam;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNegoResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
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

/// # 投诉工单(商户移动端)
///
/// 商户小程序端投诉查询与自助处理入口, 与 [cn.daxpay.open.payment.merchant.controller.trade.MchComplaintController] 端点一一对应;
/// 业务编排委托 [AppMerchantComplaintService]（薄壳转发 [cn.daxpay.open.payment.merchant.service.trade.MchComplaintService]）。
@PermCode(menuCode = PermCodes.Trade.Complaint.MENU)
@Validated
@Tag(name = "投诉工单(商户移动端)")
@RestController
@RequestMapping("/app-mch/complaint")
@RequiredArgsConstructor
public class AppMerchantComplaintController {

    private final AppMerchantComplaintService complaintService;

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

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "回复留言")
    @PostMapping("/reply")
    public Result<Void> reply(@Valid @RequestBody ComplaintReplyParam param) {
        complaintService.reply(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "反馈完结")
    @PostMapping("/finish")
    public Result<Void> finish(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        complaintService.finish(id);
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
}
