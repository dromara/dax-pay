package cn.daxpay.open.payment.app.merchant.controller.check;

import cn.daxpay.open.payment.common.check.app.AppPayConfigCheckResult;
import cn.daxpay.open.payment.common.check.app.AppPayConfigCheckService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.dao.appinfo.MchAppInfoManager;
import cn.daxpay.open.payment.merchant.entity.appinfo.MchAppInfo;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.config.ConfigErrorException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/// # 应用支付配置检查(商户移动端)
///
/// 对应 Web 商户端 [cn.daxpay.open.payment.merchant.controller.check.MchAppPayConfigCheckController]
/// (路径 `/mch/payment/app-config-check`), 镜像同一检查端点, 复用同一 [AppPayConfigCheckService]。
/// 按应用号返回支付路由/网关聚合支付配置/收银台支付项三块配置完整性, 供商户小程序端应用详情渲染配置进度卡。
/// 商户号取自 [PaymentContext], appId 归属当前登录商户校验(TenantLine 兜底之外的显式防越权)。
///
/// 不挂菜单权限码: 配置进度卡为应用详情直出内容, 登录即达;
/// 应用明细与配置修改仍由各业务管理页与权限码控制。
@Tag(name = "小程序商户端-应用支付配置检查")
@IgnoreAuth(login = true)
@Validated
@RestController
@RequestMapping("/app-mch/payment/app-config-check")
@RequiredArgsConstructor
public class AppMerchantAppPayConfigCheckController {

    private final PaymentContext paymentContext;
    private final MchAppInfoManager mchAppInfoManager;
    private final AppPayConfigCheckService appPayConfigCheckService;

    /// 当前登录商户号(上下文必有; 缺则视为会话异常)
    private String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 商户上下文缺失
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.assist.mchContextMissing");
        }
        return mchNo;
    }

    /// 按应用号检查支付配置完整性(校验 appId 归属当前商户)
    @Operation(summary = "应用支付配置检查(路由/网关聚合/收银台)")
    @GetMapping
    public Result<AppPayConfigCheckResult> check(
            @RequestParam @NotBlank(message = "{validation.field.appId.notBlank}") String appId) {
        // 应用按 appId 定位(TenantLine 已按商户行级隔离, 非本商户应用查不到), 再显式比对归属双保险
        MchAppInfo appInfo = mchAppInfoManager.findByAppId(appId)
                // 商户: 未找到指定应用的配置
                .orElseThrow(() -> new ConfigErrorException("error.payment.merchant.specifiedAppConfigNotFound"));
        if (!Objects.equals(appInfo.getMchNo(), requireMchNo())) {
            // 应用不属于当前商户(复用通用归属校验文案)
            throw new ConfigErrorException("error.payment.merchant.storeNoMatch");
        }
        return Res.ok(appPayConfigCheckService.check(appId));
    }
}
