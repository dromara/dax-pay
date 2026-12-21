package cn.daxpay.open.payment.app.merchant.controller.trade;

import cn.daxpay.open.payment.app.merchant.service.trade.AppMerchantAllocAutoRuleService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoRuleBatchParam;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoRuleResult;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 自动分账规则(商户移动端)
///
/// 商户移动端自动分账规则镜像, 对应商户 Web 版
/// [cn.daxpay.open.payment.merchant.controller.trade.alloc.AllocAutoRuleMchController];
/// 业务编排委托 [AppMerchantAllocAutoRuleService]（薄壳转发
/// [cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoRuleService]）。
/// 商户号一律取自 [PaymentContext](参数不参与, 防越权), 授权沿用分账订单菜单码。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "自动分账规则(商户移动端)")
@RestController
@RequestMapping("/app-mch/alloc-auto-rule")
@RequiredArgsConstructor
public class AppMerchantAllocAutoRuleController {

    private final AppMerchantAllocAutoRuleService allocAutoRuleService;
    private final PaymentContext paymentContext;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "按应用查询自动分账规则列表(当前商户)")
    @GetMapping("/list-by-app")
    public Result<List<AllocAutoRuleResult>> listByApp(
            @NotBlank(message = "{validation.field.appId.notBlank}") String appId) {
        return Res.ok(allocAutoRuleService.listByApp(appId, paymentContext.getMchNo()));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "更新应用的自动分账规则", description = "提交的规则将替换该应用的全部自动分账规则。省略规则列表或传空列表会清空规则。")
    @PostMapping("/save-batch")
    public Result<List<AllocAutoRuleResult>> saveBatch(@Valid @RequestBody AllocAutoRuleBatchParam param) {
        return Res.ok(allocAutoRuleService.saveBatch(param, paymentContext.getMchNo()));
    }
}
