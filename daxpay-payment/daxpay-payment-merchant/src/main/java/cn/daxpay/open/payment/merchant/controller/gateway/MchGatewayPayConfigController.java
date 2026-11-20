package cn.daxpay.open.payment.merchant.controller.gateway;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.param.gateway.GatewayPayConfigParam;
import cn.daxpay.open.payment.merchant.param.gateway.MchGatewayPayConfigParam;
import cn.daxpay.open.payment.merchant.result.appinfo.MchAppInfoResult;
import cn.daxpay.open.payment.merchant.result.gateway.GatewayPayConfigResult;
import cn.daxpay.open.payment.merchant.service.appinfo.MchAppInfoService;
import cn.daxpay.open.payment.merchant.service.gateway.GatewayPayConfigService;
import cn.daxpay.open.payment.route.service.support.PayRouteStrategyCapabilitySupport;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.dto.ChannelMchOption;
import cn.daxpay.open.platform.core.rest.dto.LabelValue;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/// # 网关支付配置（商户端, 码牌/聚合共用）
///
/// 对照运营端 [cn.daxpay.open.payment.admin.controller.merchant.gateway.GatewayPayConfigAdminController]，路径 `/mch/gateway/pay-config`。
/// 委托 [GatewayPayConfigService]；写操作强制当前上下文 mchNo，并通过 [MchAppInfoService#findByAppId] 校验应用归属。
@PermCode(menuCode = PermCodes.Merchant.GatewayPayConfig.MENU)
@Validated
@Tag(name = "网关支付配置(商户端)")
@RestController
@RequestMapping("/mch/gateway/pay-config")
@RequiredArgsConstructor
public class MchGatewayPayConfigController {

    private final GatewayPayConfigService gatewayPayConfigService;
    private final PayRouteStrategyCapabilitySupport payRouteStrategyCapabilitySupport;
    private final MchAppInfoService mchAppInfoService;
    private final PaymentContext paymentContext;

    /// 当前登录商户号
    private String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 商户上下文缺失
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.assist.mchContextMissing");
        }
        return mchNo;
    }

    /// 校验 appId 属于当前商户（findByAppId 内含 checkApp）
    private MchAppInfoResult assertAppOwned(String appId) {
        return mchAppInfoService.findByAppId(appId);
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "按应用查询网关支付配置")
    @GetMapping("/get-by-app-id")
    public Result<GatewayPayConfigResult> getByAppId(
            @NotBlank(message = "{validation.field.appId.notBlank}") String appId) {
        this.assertAppOwned(appId);
        return Res.ok(gatewayPayConfigService.findByAppId(appId));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "保存或更新网关支付配置")
    @PostMapping("/save-or-update")
    public Result<Void> saveOrUpdate(@RequestBody @Validated MchGatewayPayConfigParam param) {
        MchAppInfoResult app = this.assertAppOwned(param.getAppId());
        // 商户号以服务端记录组装(防越权), 组装为完整参数后走通用保存
        GatewayPayConfigParam saveParam = new GatewayPayConfigParam();
        saveParam.setMchNo(Objects.nonNull(app.getMchNo()) ? app.getMchNo() : this.requireMchNo());
        saveParam.setAppId(param.getAppId());
        saveParam.setLevel(param.getLevel());
        saveParam.setAutoLaunch(param.getAutoLaunch());
        saveParam.setClientEnvs(param.getClientEnvs());
        gatewayPayConfigService.saveOrUpdate(saveParam);
        return Res.ok();
    }

    /// DIRECT 模式: 按当前商户+支付渠道列通道商户（忽略请求 mchNo）
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "直接指定-通道商户候选")
    @GetMapping("/direct-channel-mch-candidates")
    public Result<List<ChannelMchOption>> listDirectChannelMchCandidates(
            @NotBlank(message = "{validation.field.provider.notBlank}") String provider) {
        return Res.ok(payRouteStrategyCapabilitySupport.listDirectChannelMchCandidates(
                this.requireMchNo(), provider));
    }

    /// DIRECT 模式: 按通道商户+支付渠道列已挂载支付能力(provider 为空返回全部)
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "直接指定-支付能力候选")
    @GetMapping("/direct-capability-candidates")
    public Result<List<LabelValue>> listDirectCapabilityCandidates(
            @NotBlank(message = "{validation.field.channelMchNo.notBlank}") String channelMchNo,
            String provider) {
        return Res.ok(payRouteStrategyCapabilitySupport.listDirectCapabilityCandidates(channelMchNo, provider));
    }
}
