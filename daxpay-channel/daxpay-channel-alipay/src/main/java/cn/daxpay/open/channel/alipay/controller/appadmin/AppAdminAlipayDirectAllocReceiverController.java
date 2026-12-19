package cn.daxpay.open.channel.alipay.controller.appadmin;

import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverBindParam;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverCreateParam;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverQuery;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverSyncParam;
import cn.daxpay.open.channel.alipay.result.direct.AlipayDirectAllocReceiverResult;
import cn.daxpay.open.channel.alipay.result.direct.AlipayDirectAllocReceiverSyncResult;
import cn.daxpay.open.channel.alipay.service.direct.AlipayDirectAllocReceiverService;
import cn.daxpay.open.channel.alipay.service.direct.AlipayDirectAllocReceiverSyncService;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 支付宝直连分账接收方管理(小程序管理端镜像)
///
/// 对应 admin 版 [AlipayDirectAllocReceiverController], 全端点镜像, 复用同一 Service 与权限码。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "小程序管理端-支付宝直连分账接收方管理")
@RestController
@RequestMapping("/app-admin/alipay/direct-alloc-receiver")
@RequiredArgsConstructor
public class AppAdminAlipayDirectAllocReceiverController {

    private final AlipayDirectAllocReceiverService alipayDirectAllocReceiverService;
    private final AlipayDirectAllocReceiverSyncService syncService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<PageResult<AlipayDirectAllocReceiverResult>> page(PageParam pageParam,
                                                                    AlipayDirectAllocReceiverQuery query) {
        return Res.ok(alipayDirectAllocReceiverService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询单条(详情页)")
    @GetMapping("/find-by-id")
    public Result<AlipayDirectAllocReceiverResult> findById(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(alipayDirectAllocReceiverService.findById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "预览选定应用的通道分账接收方差异")
    @GetMapping("/sync-preview")
    public Result<List<AlipayDirectAllocReceiverSyncResult.Item>> syncPreview(
            @RequestParam @NotBlank(message = "{validation.field.mchNo.notBlank}") String mchNo,
            @RequestParam @NotBlank(message = "{validation.field.channelMchNo.notBlank}") String channelMchNo,
            @RequestParam @NotNull(message = "{validation.field.appRefId.notNull}") Long appRefId) {
        return Res.ok(syncService.preview(mchNo, channelMchNo, appRefId));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "确认同步选定的分账接收方差异")
    @PostMapping("/sync-apply")
    public Result<AlipayDirectAllocReceiverSyncResult> syncApply(
            @RequestBody @Validated AlipayDirectAllocReceiverSyncParam param) {
        if (param.getMchNo() == null || param.getMchNo().isBlank()) {
            // 运营端同步需要明确所属商户
            throw new BizInfoException(
                    CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.mchNo.notBlank");
        }
        return Res.ok(syncService.apply(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增并绑定接收方(同步调通道, 失败记录保留)")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Validated AlipayDirectAllocReceiverCreateParam param) {
        alipayDirectAllocReceiverService.create(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "重新绑定(绑定失败/已解绑状态, 可更换绑定所用应用)")
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody @Validated AlipayDirectAllocReceiverBindParam param) {
        alipayDirectAllocReceiverService.bind(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "解绑(已绑定状态, 保留记录)")
    @PostMapping("/unbind")
    public Result<Void> unbind(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        alipayDirectAllocReceiverService.unbind(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除(仅绑定失败/已解绑状态)")
    @PostMapping("/delete")
    public Result<Void> delete(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        alipayDirectAllocReceiverService.delete(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改别名(本地备注, 不上送通道; 留空即清空)")
    @PostMapping("/update-alias")
    public Result<Void> updateAlias(@NotNull(message = "{validation.field.id.notNull}") Long id,
                                    @Size(max = 50, message = "{validation.field.alias.size}") String alias) {
        alipayDirectAllocReceiverService.updateAlias(id, alias);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账接收方下拉选项")
    @GetMapping("/options")
    public Result<List<AllocReceiverArchiveView>> options(
            @RequestParam(required = false) String mchNo,
            @RequestParam @NotBlank(message = "{validation.field.channelMchNo.notBlank}") String channelMchNo,
            @RequestParam(required = false) String keyword) {
        return Res.ok(alipayDirectAllocReceiverService.options(mchNo, channelMchNo, keyword));
    }
}
