package cn.daxpay.open.payment.merchant.controller.trade.alloc;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoRuleBatchParam;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoRuleResult;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoRuleService;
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

/// # 自动分账规则(商户端)
///
/// 入口为支付应用「收款场景设置」的自动分账卡片, 规则按「应用 + 通道商户」多行维护:
/// 按应用列举([#listByApp])与按应用批量保存([#saveBatch], 全量覆盖, 未提交的行逻辑删除)。
/// 商户号一律取登录上下文并显式传给服务层(参数不参与, 防越权), 授权沿用分账订单菜单码。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "自动分账规则(商户端)")
@RestController
@RequestMapping("/mch/alloc-auto-rule")
@RequiredArgsConstructor
public class AllocAutoRuleMchController {

    private final AllocAutoRuleService allocAutoRuleService;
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
