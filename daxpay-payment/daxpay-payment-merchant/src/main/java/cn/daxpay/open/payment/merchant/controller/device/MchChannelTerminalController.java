package cn.daxpay.open.payment.merchant.controller.device;

import cn.daxpay.open.payment.device.terminal.param.TerminalImportParam;
import cn.daxpay.open.payment.device.terminal.result.TerminalImportResult;
import cn.daxpay.open.payment.device.terminal.bo.TerminalExtraField;
import cn.daxpay.open.payment.device.terminal.param.ChannelTerminalQuery;
import cn.daxpay.open.payment.device.terminal.result.ChannelTerminalResult;
import cn.daxpay.open.payment.device.terminal.result.TerminalCapabilityResult;
import cn.daxpay.open.payment.merchant.param.device.MchChannelTerminalAddParam;
import cn.daxpay.open.payment.merchant.param.device.MchChannelTerminalRegisterParam;
import cn.daxpay.open.payment.merchant.param.device.MchChannelTerminalReportParam;
import cn.daxpay.open.payment.merchant.param.device.MchChannelTerminalUpdateParam;
import cn.daxpay.open.payment.merchant.service.device.MchChannelTerminalService;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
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

/// # 通道终端台账管理（商户端）
///
/// 商户端可维护自己名下的通道终端: 建档/修改/报备/手动调整/同步/注销/删除/解绑,
/// 业务编排委托内核 [cn.daxpay.open.payment.device.terminal.service.ChannelTerminalManageSupport];
/// 商户号由 Service 从 PaymentContext 强制写入并逐方法校验归属。
/// 权限沿用通道商户菜单(通道终端归通道商户): 查询判 view, 写操作判 manage。
@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@Validated
@Tag(name = "通道终端台账管理(商户端)")
@RestController
@RequestMapping("/mch/device/terminal/channel")
@RequiredArgsConstructor
public class MchChannelTerminalController {

    private final MchChannelTerminalService mchChannelTerminalService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道终端分页")
    @GetMapping("/page")
    public Result<PageResult<ChannelTerminalResult>> page(PageParam pageParam, ChannelTerminalQuery query) {
        return Res.ok(mchChannelTerminalService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道终端详情")
    @GetMapping("/get")
    public Result<ChannelTerminalResult> get(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(mchChannelTerminalService.get(id));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增通道终端(建档即绑定商户终端)")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Validated MchChannelTerminalAddParam param) {
        mchChannelTerminalService.add(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改通道终端(名称/备注/报备参数)")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated MchChannelTerminalUpdateParam param) {
        mchChannelTerminalService.update(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "手动调整通道终端(通道终端号/状态; 不调通道)")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated MchChannelTerminalRegisterParam param) {
        mchChannelTerminalService.register(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除通道终端(级联解绑)")
    @PostMapping("/delete")
    public Result<Void> delete(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        mchChannelTerminalService.delete(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "终端报备(调通道API; 已绑定时可不传商户终端)")
    @PostMapping("/report")
    public Result<Void> report(@RequestBody @Validated MchChannelTerminalReportParam param) {
        mchChannelTerminalService.report(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "终端状态同步(调通道API回读实际状态)")
    @PostMapping("/sync")
    public Result<Void> sync(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        mchChannelTerminalService.sync(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "终端注销(调通道API; 人工通道直接置已注销)")
    @PostMapping("/cancel")
    public Result<Void> cancel(@NotNull(message = "{validation.field.id.notNull}") Long id, String reason) {
        mchChannelTerminalService.cancel(id, reason);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "解绑当前绑定的商户终端")
    @PostMapping("/unbind")
    public Result<Void> unbind(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        mchChannelTerminalService.unbind(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道支持的终端报送类型")
    @GetMapping("/terminal-types")
    public Result<List<String>> terminalTypes(@NotBlank(message = "{validation.field.product.notBlank}") String product) {
        return Res.ok(mchChannelTerminalService.terminalTypes(product));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道差异化报备参数字段定义")
    @GetMapping("/extra-fields")
    public Result<List<TerminalExtraField>> extraFields(
            @NotBlank(message = "{validation.field.product.notBlank}") String product) {
        return Res.ok(mchChannelTerminalService.extraFields(product));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "通道终端能力(报备/注销/同步)")
    @GetMapping("/capabilities")
    public Result<TerminalCapabilityResult> capabilities(
            @NotBlank(message = "{validation.field.product.notBlank}") String product) {
        return Res.ok(mchChannelTerminalService.capabilities(product));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "查询可导入的通道终端")
    @PostMapping("/import-preview")
    public Result<List<TerminalImportResult>> importPreview(@RequestBody @Validated TerminalImportParam param) {
        return Res.ok(mchChannelTerminalService.importPreview(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "复查并导入一台已报备终端")
    @PostMapping("/import-confirm")
    public Result<Void> importConfirm(@RequestBody @Validated TerminalImportParam param) {
        mchChannelTerminalService.importConfirm(param);
        return Res.ok();
    }
}
