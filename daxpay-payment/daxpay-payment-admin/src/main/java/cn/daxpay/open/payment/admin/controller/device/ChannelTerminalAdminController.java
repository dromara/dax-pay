package cn.daxpay.open.payment.admin.controller.device;

import cn.daxpay.open.payment.device.terminal.param.TerminalImportParam;
import cn.daxpay.open.payment.device.terminal.result.TerminalImportResult;
import cn.daxpay.open.payment.device.terminal.result.TerminalCapabilityResult;
import cn.daxpay.open.payment.admin.param.device.ChannelTerminalParam;
import cn.daxpay.open.payment.admin.param.device.ChannelTerminalRegisterParam;
import cn.daxpay.open.payment.admin.param.device.ChannelTerminalReportParam;
import cn.daxpay.open.payment.admin.param.device.TerminalChannelBindParam;
import cn.daxpay.open.payment.admin.service.device.ChannelTerminalAdminService;
import cn.daxpay.open.payment.device.terminal.bo.TerminalExtraField;
import cn.daxpay.open.payment.device.terminal.param.ChannelTerminalQuery;
import cn.daxpay.open.payment.device.terminal.result.ChannelTerminalResult;
import cn.daxpay.open.payment.device.terminal.result.TerminalDeviceResult;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.core.validation.ValidationGroup;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 通道终端台账管理(运营端)
///
/// 挂在通道商户下维护(通道商户工作台终端磁贴), 权限归通道商户管理 [PermCodes.Channel.Merchant]。
@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@Validated
@Tag(name = "通道终端台账管理")
@RestController
@RequestMapping("/admin/device/terminal/channel")
@RequiredArgsConstructor
public class ChannelTerminalAdminController {

    private final ChannelTerminalAdminService channelTerminalAdminService;

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增通道终端")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Validated(ValidationGroup.add.class) ChannelTerminalParam param) {
        channelTerminalAdminService.add(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改通道终端")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(ValidationGroup.edit.class) ChannelTerminalParam param) {
        channelTerminalAdminService.update(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "手动登记通道终端")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated ChannelTerminalRegisterParam param) {
        channelTerminalAdminService.register(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道终端分页")
    @GetMapping("/page")
    public Result<PageResult<ChannelTerminalResult>> page(PageParam pageParam, ChannelTerminalQuery query) {
        return Res.ok(channelTerminalAdminService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道终端详情")
    @GetMapping("/get")
    public Result<ChannelTerminalResult> findById(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(channelTerminalAdminService.findById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "按商户查询通道终端列表")
    @GetMapping("/list-by-mch-no")
    public Result<List<ChannelTerminalResult>> listByMchNo(
            @NotBlank(message = "{validation.field.mchNo.notBlank}") String mchNo) {
        return Res.ok(channelTerminalAdminService.listByMchNo(mchNo));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除通道终端")
    @PostMapping("/delete")
    public Result<Void> delete(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        channelTerminalAdminService.delete(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "绑定商户终端")
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody @Validated TerminalChannelBindParam param) {
        channelTerminalAdminService.bind(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "解绑商户终端")
    @PostMapping("/unbind")
    public Result<Void> unbind(@RequestBody @Validated TerminalChannelBindParam param) {
        channelTerminalAdminService.unbind(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "已绑定的商户终端列表")
    @GetMapping("/bound-system-list")
    public Result<List<TerminalDeviceResult>> listBoundSystem(
            @NotNull(message = "{validation.field.id.notNull}") Long channelTerminalId) {
        return Res.ok(channelTerminalAdminService.listBoundSystem(channelTerminalId));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道支持的终端报送类型")
    @GetMapping("/terminal-types")
    public Result<List<String>> terminalTypes(@NotBlank(message = "{validation.field.product.notBlank}") String product) {
        return Res.ok(channelTerminalAdminService.terminalTypes(product));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道差异化报备参数字段定义")
    @GetMapping("/extra-fields")
    public Result<List<TerminalExtraField>> extraFields(
            @NotBlank(message = "{validation.field.product.notBlank}") String product) {
        return Res.ok(channelTerminalAdminService.extraFields(product));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "终端报备(调通道API; 未绑定时报备需选择商户终端)")
    @PostMapping("/report")
    public Result<Void> report(@RequestBody @Validated ChannelTerminalReportParam param) {
        channelTerminalAdminService.report(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "终端注销(调通道API; 人工通道直接置已注销)")
    @PostMapping("/cancel")
    public Result<Void> cancel(@NotNull(message = "{validation.field.id.notNull}") Long id, String reason) {
        channelTerminalAdminService.cancel(id, reason);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "终端状态同步(调通道API回读实际状态)")
    @PostMapping("/sync")
    public Result<Void> sync(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        channelTerminalAdminService.sync(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "查询可导入的通道终端")
    @PostMapping("/import-preview")
    public Result<List<TerminalImportResult>> importPreview(@RequestBody @Validated TerminalImportParam param) {
        return Res.ok(channelTerminalAdminService.importPreview(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "复查并导入一台已报备终端")
    @PostMapping("/import-confirm")
    public Result<Void> importConfirm(@RequestBody @Validated TerminalImportParam param) {
        channelTerminalAdminService.importConfirm(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "终端操作能力")
    @GetMapping("/capabilities")
    public Result<TerminalCapabilityResult> capabilities(
            @NotBlank(message = "{validation.field.product.notBlank}") String product) {
        return Res.ok(channelTerminalAdminService.capabilities(product));
    }
}
