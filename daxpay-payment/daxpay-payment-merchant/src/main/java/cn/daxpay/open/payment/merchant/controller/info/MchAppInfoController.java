package cn.daxpay.open.payment.merchant.controller.info;

import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.core.validation.ValidationGroup;
import cn.daxpay.open.payment.merchant.param.appinfo.MchAppInfoAllocationParam;
import cn.daxpay.open.payment.merchant.param.appinfo.MchAppInfoParam;
import cn.daxpay.open.payment.merchant.param.appinfo.MchAppInfoQuery;
import cn.daxpay.open.payment.merchant.result.appinfo.MchAppInfoResult;
import cn.daxpay.open.payment.merchant.result.appinfo.MchAppOptionResult;
import cn.daxpay.open.payment.merchant.service.appinfo.MchAppInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/// # 商户应用配置
///
@PermCode(menuCode = PermCodes.Merchant.App.MENU)
@Validated
@Tag(name = "商户应用配置")
@RestController
@RequestMapping("/mch/app-info")
@RequiredArgsConstructor
public class MchAppInfoController {
    private final MchAppInfoService mchAppInfoService;

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增商户应用")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Validated(ValidationGroup.add.class) MchAppInfoParam param){
        mchAppInfoService.add(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改商户应用")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(ValidationGroup.edit.class) MchAppInfoParam param){
        mchAppInfoService.update(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "更新应用码牌默认分账")
    @PostMapping("/update-allocation")
    public Result<Void> updateAllocation(@RequestBody @Validated MchAppInfoAllocationParam param){
        mchAppInfoService.updateAllocation(param.getAppId(), param.getAllocation());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "商户应用分页")
    @GetMapping("/page")
    public Result<PageResult<MchAppInfoResult>> page(PageParam pageParam, MchAppInfoQuery query){
        return Res.ok(mchAppInfoService.page(pageParam, query));
    }

    /// 统一应用选择器数据源(商户上下文强制): 关键字/状态过滤 + limit
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "商户应用下拉选项(远程搜索)")
    @GetMapping("/options")
    public Result<PageResult<MchAppOptionResult>> options(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "false") boolean includeDisabled,
            @RequestParam(required = false, defaultValue = "20") Integer limit) {
        return Res.ok(mchAppInfoService.options(keyword, null, includeDisabled, limit));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "商户应用列表")
    @GetMapping("/list")
    public Result<List<MchAppInfoResult>> list(){
        return Res.ok(mchAppInfoService.list());
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "启用商户应用列表(下拉选择器用)")
    @GetMapping("/enable-list")
    public Result<List<MchAppInfoResult>> enableList(){
        return Res.ok(mchAppInfoService.enableList(null));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "根据id查询商户应用")
    @GetMapping("/get")
    public Result<MchAppInfoResult> findById(@NotNull(message = "{validation.field.id.notNull}")Long id){
        return Res.ok(mchAppInfoService.findById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "根据应用AppId获取应用详情")
    @GetMapping("/get-by-app-id")
    public Result<MchAppInfoResult> findByAppId(@NotNull(message = "{validation.field.appId.notBlank}") String appId) {
        return Res.ok(mchAppInfoService.findByAppId(appId));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除商户应用")
    @PostMapping("/delete")
    public Result<Void> delete(@NotNull(message = "{validation.field.id.notNull}") Long id){
        mchAppInfoService.delete(id);
        return Res.ok();
    }

        @PermCode(code = PermCodes.Action.MANAGE)
        @Operation(summary = "设置默认商户应用")
        @PostMapping("/set-default")
        public Result<Void> setDefault(@NotNull(message = "{validation.field.id.notNull}") Long id){
        mchAppInfoService.setDefault(id);
        return Res.ok();
    }

        @PermCode(code = PermCodes.Action.MANAGE)
        @Operation(summary = "取消默认商户应用")
        @PostMapping("/clear-default")
        public Result<Void> clearDefault(@NotNull(message = "{validation.field.id.notNull}") Long id){
        mchAppInfoService.clearDefault(id);
        return Res.ok();
    }

}
