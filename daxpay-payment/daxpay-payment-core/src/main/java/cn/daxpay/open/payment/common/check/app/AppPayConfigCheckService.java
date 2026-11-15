package cn.daxpay.open.payment.common.check.app;

import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import cn.daxpay.open.payment.merchant.dao.gateway.GatewayCashierItemManager;
import cn.daxpay.open.payment.merchant.dao.gateway.GatewayPayClientEnvManager;
import cn.daxpay.open.payment.merchant.dao.gateway.GatewayPayConfigManager;
import cn.daxpay.open.payment.merchant.entity.gateway.GatewayCashierItem;
import cn.daxpay.open.payment.merchant.entity.gateway.GatewayPayConfig;
import cn.daxpay.open.payment.merchant.enums.AggregateConfigLevelEnum;
import cn.daxpay.open.payment.route.dao.basic.PayRouteBasicConfigManager;
import cn.daxpay.open.payment.route.dao.scene.PayRouteSceneConfigManager;
import cn.daxpay.open.payment.route.dao.strategy.PayRouteStrategyManager;
import cn.daxpay.open.payment.route.entity.strategy.PayRouteStrategy;
import cn.daxpay.open.platform.core.enums.pay.route.PayRouteModeEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 应用支付配置检查服务(B1 场景: 路由/网关聚合/收银台三卡)
///
/// 按 appId 检查下单前置的三块配置完整性, 判定纯只读(全部走 Manager):
/// - payRoute: 存在 [PayRouteStrategy], 且其模式下映射明细非空
///   (基础模式→`pay_route_basic_config` 非空; 场景模式→`pay_route_scene_config` 非空)
/// - gatewayPayConfig: 存在 [GatewayPayConfig] 且子表 `GatewayPayClientEnv` 非空;
///   例外: 配置深度为 AUTO(跟随通道路由)时子表按设计可空, 主配置存在即视为已配置
/// - cashier: 该应用至少配置一条 [cn.daxpay.open.payment.merchant.entity.gateway.GatewayCashierItem]
///
/// 查询走租户拦截: 商户端上下文自动按 mch_no 隔离, 运营端跨商户全局查。
/// appId 归属校验由各端 Controller 自行完成(商户端校验归属, 运营端显式传参)。
@Service
@RequiredArgsConstructor
public class AppPayConfigCheckService {

    private final PayRouteStrategyManager payRouteStrategyManager;
    private final PayRouteBasicConfigManager payRouteBasicConfigManager;
    private final PayRouteSceneConfigManager payRouteSceneConfigManager;
    private final GatewayPayConfigManager gatewayPayConfigManager;
    private final GatewayPayClientEnvManager gatewayPayClientEnvManager;
    private final GatewayCashierItemManager gatewayCashierItemManager;

    /// 检查指定应用的支付配置完整性(三块独立判定)
    public AppPayConfigCheckResult check(String appId) {
        return new AppPayConfigCheckResult()
                .setPayRoute(checkPayRoute(appId))
                .setGatewayPayConfig(checkGatewayPayConfig(appId))
                .setCashier(checkCashier(appId));
    }

    /// 支付路由: 策略存在 + 模式下映射明细非空
    private CheckBlock checkPayRoute(String appId) {
        PayRouteStrategy strategy = payRouteStrategyManager.findByAppId(appId).orElse(null);
        if (Objects.isNull(strategy)) {
            // 未创建路由策略
            return CheckBlock.unconfigured(ChannelConfigFieldEnum.ROUTE_STRATEGY_MISSING);
        }
        boolean hasMapping = PayRouteModeEnum.BASIC.getCode().equals(strategy.getMode())
                ? !payRouteBasicConfigManager.findByStrategyId(strategy.getId()).isEmpty()
                : !payRouteSceneConfigManager.findByStrategyId(strategy.getId()).isEmpty();
        return hasMapping
                ? CheckBlock.configured()
                : CheckBlock.unconfigured(ChannelConfigFieldEnum.ROUTE_MAPPING_MISSING);
    }

    /// 网关聚合支付配置: 主配置存在 + 子表明细非空(AUTO 深度子表按设计可空)
    private CheckBlock checkGatewayPayConfig(String appId) {
        GatewayPayConfig config = gatewayPayConfigManager.findByAppId(appId).orElse(null);
        if (Objects.isNull(config)) {
            // 网关支付配置未创建(含子表明细整体缺失)
            return CheckBlock.unconfigured(ChannelConfigFieldEnum.GATEWAY_CLIENT_ENV_MISSING);
        }
        // AUTO 跟随通道路由: 子表无需配置, 主配置存在即已配置
        if (AggregateConfigLevelEnum.AUTO.getCode().equals(config.getLevel())) {
            return CheckBlock.configured();
        }
        boolean hasEnv = !gatewayPayClientEnvManager.findByConfigId(config.getId()).isEmpty();
        return hasEnv
                ? CheckBlock.configured()
                : CheckBlock.unconfigured(ChannelConfigFieldEnum.GATEWAY_CLIENT_ENV_MISSING);
    }

    /// 收银台支付项: 该应用至少配置一条
    private CheckBlock checkCashier(String appId) {
        boolean existed = gatewayCashierItemManager.lambdaQuery()
                .eq(GatewayCashierItem::getAppId, appId)
                .exists();
        return existed
                ? CheckBlock.configured()
                : CheckBlock.unconfigured(ChannelConfigFieldEnum.CASHIER_ITEM_MISSING);
    }
}
