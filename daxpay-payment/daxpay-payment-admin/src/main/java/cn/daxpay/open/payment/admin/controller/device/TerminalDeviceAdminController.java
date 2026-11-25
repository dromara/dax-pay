package cn.daxpay.open.payment.admin.controller.device;

import cn.daxpay.open.payment.admin.param.device.TerminalChannelBindParam;
import cn.daxpay.open.payment.admin.param.device.TerminalDeviceParam;
import cn.daxpay.open.payment.admin.service.device.TerminalDeviceAdminService;
import cn.daxpay.open.payment.device.terminal.param.TerminalBindStoreParam;
import cn.daxpay.open.payment.device.terminal.param.TerminalDeviceQuery;
import cn.daxpay.open.payment.device.terminal.result.ChannelTerminalResult;
import cn.daxpay.open.payment.device.terminal.result.TerminalDeviceResult;
import cn.daxpay.open.payment.device.terminal.result.TerminalOptionResult;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 商户终端管理(运营端)
@PermCode(menuCode = PermCodes.Merchant.Terminal.MENU)
@Validated
@Tag(name = "商户终端管理")
@RestController
@RequestMapping("/admin/device/terminal/system")
@RequiredArgsConstructor
public class TerminalDeviceAdminController {

    private final TerminalDeviceAdminService terminalDeviceAdminService;

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增商户终端")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Validated(ValidationGroup.add.class) TerminalDeviceParam param) {
        terminalDeviceAdminService.add(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改商户终端")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(ValidationGroup.edit.class) TerminalDeviceParam param) {
        terminalDeviceAdminService.update(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "商户终端分页")
    @GetMapping("/page")
    public Result<PageResult<TerminalDeviceResult>> page(PageParam pageParam, TerminalDeviceQuery query) {
        return Res.ok(terminalDeviceAdminService.page(pageParam, query));
    }

    /// 统一系统终端选择器数据源: 关键字/商户/门店/状态过滤 + limit, 返回 total 供前端展示匹配数
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "商户终端下拉选项(远程搜索)")
    @GetMapping("/options")
    public Result<PageResult<TerminalOptionResult>> options(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String mchNo,
            @RequestParam(required = false) String storeNo,
            @RequestParam(required = false) Boolean storeUnassigned,
            @RequestParam(required = false, defaultValue = "false") boolean includeDisabled,
            @RequestParam(required = false, defaultValue = "20") Integer limit) {
        return Res.ok(terminalDeviceAdminService.options(
                keyword, mchNo, storeNo, storeUnassigned, includeDisabled, limit));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "商户终端总览分页(只读, 含关联通道终端)")
    @GetMapping("/overview-page")
    public Result<PageResult<TerminalDeviceResult>> overviewPage(PageParam pageParam, TerminalDeviceQuery query) {
        return Res.ok(terminalDeviceAdminService.overviewPage(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "商户终端详情")
    @GetMapping("/get")
    public Result<TerminalDeviceResult> findById(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(terminalDeviceAdminService.findById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "按商户查询商户终端列表")
    @GetMapping("/list-by-mch-no")
    public Result<List<TerminalDeviceResult>> listByMchNo(
            @NotBlank(message = "{validation.field.mchNo.notBlank}") String mchNo) {
        return Res.ok(terminalDeviceAdminService.listByMchNo(mchNo));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除商户终端")
    @PostMapping("/delete")
    public Result<Void> delete(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        terminalDeviceAdminService.delete(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "设为门店默认终端(同门店先清后设)")
    @PostMapping("/set-default")
    public Result<Void> setDefault(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        terminalDeviceAdminService.setDefault(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "取消门店默认终端")
    @PostMapping("/clear-default")
    public Result<Void> clearDefault(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        terminalDeviceAdminService.clearDefault(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "批量绑定门店")
    @PostMapping("/bind-store-batch")
    public Result<Void> bindStoreBatch(@RequestBody @Validated TerminalBindStoreParam param) {
        terminalDeviceAdminService.bindStoreBatch(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "绑定通道终端")
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody @Validated TerminalChannelBindParam param) {
        terminalDeviceAdminService.bind(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "解绑通道终端")
    @PostMapping("/unbind")
    public Result<Void> unbind(@RequestBody @Validated TerminalChannelBindParam param) {
        terminalDeviceAdminService.unbind(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "已绑定的通道终端列表")
    @GetMapping("/bound-channel-list")
    public Result<List<ChannelTerminalResult>> listBoundChannel(
            @NotBlank(message = "{validation.field.type.notBlank}") String terminalNo) {
        return Res.ok(terminalDeviceAdminService.listBoundChannel(terminalNo));
    }
}
