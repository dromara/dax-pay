package cn.daxpay.open.payment.app.admin.controller.merchant.store;

import cn.daxpay.open.payment.app.admin.service.merchant.store.AppAdminMchStoreInfoService;
import cn.daxpay.open.payment.merchant.param.store.MchStoreInfoParam;
import cn.daxpay.open.payment.merchant.param.store.MchStoreInfoQuery;
import cn.daxpay.open.payment.merchant.result.store.MchStoreInfoResult;
import cn.daxpay.open.payment.merchant.result.store.MchStoreOptionResult;
import cn.daxpay.open.payment.merchant.result.store.MchStoreOverviewResult;
import cn.daxpay.open.payment.merchant.service.store.MchStoreInfoService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

/// 运营移动端-门店信息管理
@PermCode(menuCode = PermCodes.Merchant.Store.MENU)
@Validated
@Tag(name = "运营移动端-门店信息管理")
@RestController
@RequestMapping("/app-admin/merchant/store")
@RequiredArgsConstructor
public class AppAdminMchStoreInfoController {

    private final AppAdminMchStoreInfoService mchStoreInfoService;

    // Web 端同款核心服务, list-all/overview/set-app 镜像端点直接复用
    private final MchStoreInfoService coreMchStoreInfoService;

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增门店")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Validated(ValidationGroup.add.class) MchStoreInfoParam param) {
        mchStoreInfoService.add(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改门店")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(ValidationGroup.edit.class) MchStoreInfoParam param) {
        mchStoreInfoService.update(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "门店分页")
    @GetMapping("/page")
    public Result<PageResult<MchStoreInfoResult>> page(PageParam pageParam, MchStoreInfoQuery query) {
        return Res.ok(mchStoreInfoService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "门店下拉选项(远程搜索)")
    @GetMapping("/options")
    public Result<PageResult<MchStoreOptionResult>> options(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String mchNo,
            @RequestParam(required = false, defaultValue = "false") boolean includeDisabled,
            @RequestParam(required = false, defaultValue = "20") Integer limit) {
        return Res.ok(coreMchStoreInfoService.options(keyword, mchNo, includeDisabled, limit));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "按商户号查询全部门店(门店管理卡片墙用)")
    @GetMapping("/list-all")
    public Result<List<MchStoreInfoResult>> listAll(@NotBlank(message = "{validation.field.mchNo.notBlank}") String mchNo) {
        return Res.ok(coreMchStoreInfoService.listAllByMchNo(mchNo));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "根据id查询门店")
    @GetMapping("/get")
    public Result<MchStoreInfoResult> findById(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(mchStoreInfoService.findById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "门店概况聚合(详情工作台)")
    @GetMapping("/overview")
    public Result<MchStoreOverviewResult> overview(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(coreMchStoreInfoService.overview(id));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除门店")
    @PostMapping("/delete")
    public Result<Void> delete(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        mchStoreInfoService.delete(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "设为默认门店")
    @PostMapping("/set-default")
    public Result<Void> setDefault(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        mchStoreInfoService.setDefault(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "取消默认门店")
    @PostMapping("/clear-default")
    public Result<Void> clearDefault(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        mchStoreInfoService.clearDefault(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "设置/清空门店默认应用")
    @PostMapping("/set-app")
    public Result<Void> setApp(@NotNull(message = "{validation.field.id.notNull}") Long id, String appId) {
        coreMchStoreInfoService.setApp(id, appId);
        return Res.ok();
    }
}
