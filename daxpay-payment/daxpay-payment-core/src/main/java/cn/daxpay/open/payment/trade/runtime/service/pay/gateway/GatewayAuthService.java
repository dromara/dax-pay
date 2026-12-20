package cn.daxpay.open.payment.trade.runtime.service.pay.gateway;

import cn.daxpay.open.payment.auth.UnifiedAuthService;
import cn.daxpay.open.payment.merchant.dao.gateway.GatewayCashierItemManager;
import cn.daxpay.open.payment.merchant.entity.gateway.GatewayCashierItem;
import cn.daxpay.open.payment.merchant.enums.CashierItemResolveModeEnum;
import cn.daxpay.open.payment.merchant.enums.ClientEnvEnum;
import cn.daxpay.open.payment.merchant.enums.ClientRuntimeEnum;
import cn.daxpay.open.payment.merchant.enums.CodePayFormEnum;
import cn.daxpay.open.payment.merchant.enums.GatewayCashierTypeEnum;
import cn.daxpay.open.payment.merchant.service.gateway.GatewayPayConfigResolveService;
import cn.daxpay.open.payment.route.service.model.RouteSnapshot;
import cn.daxpay.open.payment.route.service.runtime.PayRouteService;
import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.GatewayPayTypeEnum;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.support.GatewayRoutePinStore;
import cn.daxpay.open.payment.unipay.param.assist.GenerateAuthUrlParam;
import cn.daxpay.open.payment.unipay.param.gateway.GatewayAuthUrlParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.unipay.result.assist.AuthUrlResult;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.payment.douyin.facade.DouyinAppFacade;
import cn.daxpay.open.payment.douyin.facade.DyAppView;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.unipay.ChannelAuthTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;

/// # 网关 H5 授权服务
///
/// 公开端(无商户签名)根据网关订单生成 OAuth 链接, 用于收银台/聚合页取 openId。
/// 统一委托 [UnifiedAuthService]:
/// - **支付宝**: 服务内走平台级 OAuth(本服务跳过通道路由)
/// - **微信/抖音**: 先解析支付路由再交 UnifiedAuthService → 支付产品策略
@Slf4j
@Service
@RequiredArgsConstructor
public class GatewayAuthService {

    private static final Set<String> MINI_CLIENT_ENVS = Set.of(
            ClientEnvEnum.WECHAT.getCode(),
            ClientEnvEnum.ALIPAY.getCode(),
            ClientEnvEnum.UNION_PAY.getCode(),
            ClientEnvEnum.DOUYIN.getCode()
    );

    /// 网关 H5 授权支持的认证类型
    private static final Set<ChannelAuthTypeEnum> SUPPORTED_AUTH_TYPES = Set.of(
            ChannelAuthTypeEnum.ALIPAY,
            ChannelAuthTypeEnum.WECHAT,
            ChannelAuthTypeEnum.DOUYIN
    );

    /// 授权回跳允许的站内业务路由前缀(与网关 H5 路由一致: cashier 收银台 / aggregate 聚合 / h 码牌)
    private static final Set<String> RETURN_PATH_PREFIXES = Set.of("cashier", "aggregate", "h");

    private final GatewayPayAssistService gatewayPayAssistService;
    private final UnifiedAuthService unifiedAuthService;
    private final GatewayPayConfigResolveService gatewayPayConfigResolveService;
    private final PayRouteService payRouteService;
    private final GatewayCashierItemManager gatewayCashierItemManager;
    private final WxAppFacade wxAppFacade;
    private final DouyinAppFacade douyinAppFacade;
    /// 路由钉住存储(待支付状态选定的通道商户/能力, 供下单入口沿用)
    private final GatewayRoutePinStore gatewayRoutePinStore;

    /// 生成授权链接
    public AuthUrlResult generateAuthUrl(GatewayAuthUrlParam param) {
        GatewayPayOrder order = gatewayPayAssistService.getOrderAndCheck(param.getOrderNo());
        ChannelAuthTypeEnum authType = ChannelAuthTypeEnum.findByCode(param.getAuthType());

        if (!SUPPORTED_AUTH_TYPES.contains(authType)) {
            // 网关: 不支持的客户端环境
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.clientEnvNotSupport");
        }

        GenerateAuthUrlParam authParam = new GenerateAuthUrlParam();
        authParam.setMchNo(order.getMchNo());
        authParam.setAppId(order.getAppId());
        // returnPath 校验: 仅允许站内相对路径, 禁止外链防开放重定向(本接口为公开无签名端点)
        authParam.setReturnPath(validateReturnPath(param.getReturnPath()));
        authParam.setAuthType(authType.getCode());

        // 支付宝由 UnifiedAuthService 走平台 OAuth, 无需通道应用路由; 微信/抖音须同源 resolve
        if (authType != ChannelAuthTypeEnum.ALIPAY) {
            AuthRouteSnapshot route = resolveRoute(order, param);
            authParam.setChannelMchNo(route.channelMchNo());
            // 微信/抖音认证: 入口层 resolve 选定应用, 把档位+主键塞入 param 供策略查密钥
            RouteSnapshot resolved = resolveChannelAppRef(order.getMchNo(), route, authParam, authType);
            if (!route.replay() && !resolved.equals(route.pinned())) {
                writePin(order, route.pinField(), resolved);
                writePin(order, route.methodField(), resolved);
            }
        }
        return unifiedAuthService.generateAuthUrl(authParam);
    }

    /// 解析通道路由: 订单已锁定优先用快照; 否则按聚合/收银台与支付同源解析
    ///
    /// 待支付状态先读路由钉住: 命中则沿用首次授权选定的通道商户(资金落点不漂移),
    /// 未命中才真实选路并把结果钉住, 供下单入口读取。
    private AuthRouteSnapshot resolveRoute(GatewayPayOrder order, GatewayAuthUrlParam param) {
        // 支付中已回填通道信息: 与锁定通道同源, 避免二次路由漂移
        if (Objects.equals(order.getStatus(), GatewayOrderStatusEnum.PAYING.getCode())
                && StrUtil.isNotBlank(order.getChannelMchNo())
                && StrUtil.isNotBlank(order.getProduct())) {
            return new AuthRouteSnapshot(
                    order.getProduct(),
                    order.getChannelMchNo(),
                    order.getCapability(),
                    order.getChannelAppId(), true,
                    new RouteSnapshot(order.getChannelMchNo(), order.getCapability(), order.getSpAppId(), order.getSubAppId()),
                    null, null);
        }

        String gatewayType = order.getGatewayType();
        if (Objects.equals(gatewayType, GatewayPayTypeEnum.AGGREGATE.getCode())) {
            return resolveAggregateRoute(order, param);
        }
        if (Objects.equals(gatewayType, GatewayPayTypeEnum.CASHIER.getCode())) {
            return resolveCashierRoute(order, param);
        }
        // 网关: 网关订单类型不匹配
        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.gateway.typeMismatch");
    }

    /// 聚合: ClientEnvPayResolve + PayRouteService(与 AggregatePayService 同源)
    private AuthRouteSnapshot resolveAggregateRoute(GatewayPayOrder order, GatewayAuthUrlParam param) {
        if (StrUtil.isBlank(param.getClientEnv())) {
            // 参数校验: 客户端环境不能为空
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "validation.field.clientEnv.notBlank");
        }
        ClientEnvEnum clientEnv = ClientEnvEnum.findByCode(param.getClientEnv());
        ClientRuntimeEnum runtime = ClientRuntimeEnum.ofOrDefault(param.getRuntime());
        // 运行形态映射为配置形态(统一配置按 payForm 查表)
        CodePayFormEnum payForm = CodePayFormEnum.fromRuntime(runtime);
        var resolved = gatewayPayConfigResolveService.resolveRequired(order.getAppId(), clientEnv, payForm);

        // 钉住字段 = 支付方式(DIRECT 且方式为空时由能力反推)
        String pinField = this.resolvePinField(resolved.method(), resolved.channelMchNo(), resolved.capability());
        RouteSnapshot pinned = this.readPin(order, pinField);

        NormalPayParam routeParam = new NormalPayParam();
        routeParam.setMchNo(order.getMchNo());
        routeParam.setAppId(order.getAppId());
        routeParam.setMethod(resolved.method());
        routeParam.setChannelMchNo(resolved.channelMchNo());
        routeParam.setCapability(resolved.capability());
        if (pinned != null) {
            payRouteService.resolve(routeParam, pinned);
        } else {
            payRouteService.resolve(routeParam);
        }
        return new AuthRouteSnapshot(routeParam.getProduct(), routeParam.getChannelMchNo(),
                routeParam.getCapability(), order.getRequestChannelAppId(), false, pinned, pinField, null);
    }

    /// 收银台: 按 itemId 解析 METHOD/DIRECT 后再路由(与 CashierPayService 同源)
    private AuthRouteSnapshot resolveCashierRoute(GatewayPayOrder order, GatewayAuthUrlParam param) {
        if (Objects.isNull(param.getItemId())) {
            // 参数校验: 收银台支付项 ID 不能为空
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "validation.field.itemId.notBlank");
        }
        if (StrUtil.isBlank(param.getCashierType())) {
            // 参数校验: 收银台类型不能为空
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "validation.field.cashierType.notBlank");
        }
        GatewayCashierTypeEnum typeEnum = GatewayCashierTypeEnum.findByCode(param.getCashierType());
        String bucketClientEnv = normalizeClientEnvForBucket(typeEnum, param.getClientEnv());
        GatewayCashierItem item = loadAndCheckItem(param.getItemId(), order.getAppId(), typeEnum, bucketClientEnv);

        String method = null;
        String channelMchNo = null;
        String capability = null;
        CashierItemResolveModeEnum resolveMode = CashierItemResolveModeEnum.findByCode(item.getResolveMode());
        switch (resolveMode) {
            case METHOD -> {
                if (StrUtil.isBlank(item.getMethod())) {
                    // 网关: 指定支付方式时支付方式必填
                    throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                            "pay.error.gateway.cashierItemMethodRequired");
                }
                method = item.getMethod();
            }
            case DIRECT -> {
                if (StrUtil.isBlank(item.getChannelMchNo()) || StrUtil.isBlank(item.getCapability())) {
                    // 网关: 直接指定时通道商户号必填
                    throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                            "pay.error.gateway.cashierItemChannelMchRequired");
                }
                channelMchNo = item.getChannelMchNo();
                capability = item.getCapability();
                method = item.getMethod();
            }
            default -> {
                // 网关: 不支持的客户端环境
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.error.gateway.clientEnvNotSupport");
            }
        }

        // 收银台钉住字段 = 支付项 ID
        String itemField = String.valueOf(param.getItemId());
        RouteSnapshot pinned = this.readPin(order, itemField);

        NormalPayParam routeParam = new NormalPayParam();
        routeParam.setMchNo(order.getMchNo());
        routeParam.setAppId(order.getAppId());
        routeParam.setMethod(method);
        routeParam.setChannelMchNo(channelMchNo);
        routeParam.setCapability(capability);
        if (pinned != null) {
            payRouteService.resolve(routeParam, pinned);
        } else {
            payRouteService.resolve(routeParam);
            // 按支付项 ID 钉住; METHOD 模式再按支付方式钉住一份, 供拿不到支付项 ID 的下单入口读取
            // (DIRECT 模式的通道商户来自支付项本身, 不同支付项可能反推出同一支付方式, 按方式钉住会串单)
        }
        return new AuthRouteSnapshot(routeParam.getProduct(), routeParam.getChannelMchNo(),
                routeParam.getCapability(), order.getRequestChannelAppId(), false, pinned, itemField,
                resolveMode == CashierItemResolveModeEnum.METHOD ? routeParam.getMethod() : null);
    }

    /// 读取钉住的路由快照, 未命中返回 null
    private RouteSnapshot readPin(GatewayPayOrder order, String pinField) {
        if (StrUtil.isBlank(pinField)) {
            return null;
        }
        return gatewayRoutePinStore.get(order.getOrderNo(), pinField).orElse(null);
    }

    /// 真实选路成功后钉住(随订单过期失效)
    private void writePin(GatewayPayOrder order, String pinField, RouteSnapshot snapshot) {
        if (StrUtil.isBlank(pinField) || StrUtil.isBlank(snapshot.channelMchNo())) {
            return;
        }
        gatewayRoutePinStore.put(order.getOrderNo(), pinField,
                snapshot,
                GatewayRoutePinStore.resolveTtl(order.getExpiredTime()));
    }

    /// 钉住字段: 支付方式优先, DIRECT 且支付方式为空时由(通道商户, 能力)反推, 再按能力兜底
    private String resolvePinField(String method, String channelMchNo, String capability) {
        if (StrUtil.isNotBlank(method)) {
            return method;
        }
        if (StrUtil.isNotBlank(channelMchNo)) {
            String inferred = payRouteService.inferMethodForCapability(channelMchNo, capability);
            if (StrUtil.isNotBlank(inferred)) {
                return inferred;
            }
        }
        return StrUtil.isBlank(capability) ? null : capability;
    }

    /// 加载收银台支付项并校验归属与类型分桶
    private GatewayCashierItem loadAndCheckItem(Long itemId, String appId,
                                                GatewayCashierTypeEnum typeEnum, String bucketClientEnv) {
        GatewayCashierItem item = gatewayCashierItemManager.findById(itemId)
                // 网关: 收银台支付项不存在
                .orElseThrow(() -> new DataNotExistException("pay.error.gateway.cashierItemNotFound"));
        if (!Objects.equals(item.getAppId(), appId)) {
            // 网关: 收银台支付项不存在（应用号不匹配）
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.cashierItemNotFound");
        }
        if (!Objects.equals(item.getCashierType(), typeEnum.getCode())) {
            // 网关: 收银台支付项不存在（类型不匹配）
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.cashierItemNotFound");
        }
        if (!typeEnum.requiresClientEnv()) {
            if (StrUtil.isNotBlank(item.getClientEnv())) {
                // 网关: 收银台支付项不存在（类型与环境不匹配）
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.error.gateway.cashierItemNotFound");
            }
        } else if (!Objects.equals(item.getClientEnv(), bucketClientEnv)) {
            // 网关: 收银台支付项不存在（环境不匹配）
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.cashierItemNotFound");
        }
        return item;
    }

    /// 规范化分桶用 clientEnv: WEB 固定 null; H5 五档; MINI 四档(无 browser)
    private String normalizeClientEnvForBucket(GatewayCashierTypeEnum typeEnum, String clientEnv) {
        if (!typeEnum.requiresClientEnv()) {
            return null;
        }
        if (StrUtil.isBlank(clientEnv)) {
            // 网关: H5收银台必须指定客户端环境
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.clientEnvRequired");
        }
        ClientEnvEnum env = ClientEnvEnum.findByCode(clientEnv);
        if (typeEnum == GatewayCashierTypeEnum.MINI && !MINI_CLIENT_ENVS.contains(env.getCode())) {
            // 网关: 不支持的客户端环境
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.clientEnvNotSupport");
        }
        return env.getCode();
    }

    /// 通道认证: 入口层 resolve 选定应用, 把档位 + 主键塞入 param
    ///
    /// 认证只取一个应用做 OAuth。微信服务商使用双应用支付解析器，其余场景走单应用 resolve
    /// (通道档优先、平台档兜底, 遵循"先查通道后查平台"原则)。
    /// 档位语义通道无关, 统一写入 appScope/appRefId:
    /// - **微信**: [WxAppFacade#resolve] 按 capability 选应用
    /// - **抖音**: [DouyinAppFacade#resolvePaymentWebApp] 固定选网站应用(web_app)
    private RouteSnapshot resolveChannelAppRef(String mchNo, AuthRouteSnapshot route,
                                      GenerateAuthUrlParam authParam, ChannelAuthTypeEnum authType) {
        RouteSnapshot selected = route.pinned() != null ? route.pinned()
                : new RouteSnapshot(route.channelMchNo(), route.capability());
        if (authType == ChannelAuthTypeEnum.WECHAT) {
            WxAppView app;
            if (ProductEnum.WECHAT_ISV.getCode().equals(route.product())) {
                // 与服务商支付凭证完全同源：有子应用时授权给 sub，否则授权给 sp。
                if (StrUtil.isNotBlank(selected.spAppId())) {
                    app = wxAppFacade.resolveSnapshotPayer(mchNo, selected.spAppId(), selected.subAppId());
                } else {
                    if (route.replay() || StrUtil.isNotBlank(selected.subAppId())) {
                        // 续付或授权快照缺少服务商应用，不能重新选择授权身份。
                        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                                "pay.error.gateway.channelAppMismatch");
                    }
                    var pair = wxAppFacade.resolvePaymentPair(mchNo, route.channelMchNo(), route.capability(),
                            route.channelAppId());
                    app = pair.merchant() == null ? pair.platform() : pair.merchant();
                    selected = new RouteSnapshot(route.channelMchNo(), route.capability(), pair.platform().wxAppId(),
                            pair.merchant() == null ? null : pair.merchant().wxAppId());
                }
            } else {
                app = wxAppFacade.resolve(mchNo, route.channelMchNo(), route.capability(),
                        route.channelAppId(), route.product());
            }
            // 未登记应用透传视图无密钥档案, 平台承接的 OAuth 换不了 openid, 明确拦截
            if (app.id() == null) {
                throw new DataNotExistException("error.payment.wx.channelAppIdNotRegistered", app.wxAppId());
            }
            authParam.setAppScope(app.scope().getCode());
            authParam.setAppRefId(app.id());
        }
        else if (authType == ChannelAuthTypeEnum.DOUYIN) {
            // 抖音 H5 silent_auth 固定使用网站应用(web_app)
            DyAppView app = douyinAppFacade.resolvePaymentWebApp(
                    mchNo, route.channelMchNo(), route.capability(), route.channelAppId());
            authParam.setAppScope(app.scope().getCode());
            authParam.setAppRefId(app.id());
        }
        return selected;
    }

    /// 路由快照(供组装 GenerateAuthUrlParam; product/channelAppId 仅授权链路内部使用)
    private record AuthRouteSnapshot(String product, String channelMchNo, String capability, String channelAppId,
                                     boolean replay, RouteSnapshot pinned, String pinField, String methodField) {
    }

    /// 校验授权回跳 returnPath: 仅允许站内业务页相对路径, 禁止外链与伪协议
    ///
    /// 本接口经 [cn.daxpay.open.payment.unipay.client.controller.GatewayClientController] 对外公开(无商户签名),
    /// 若允许任意 URL 会被构造用于开放重定向。网关 H5 的 returnPath 原本是前端落地页跳回业务页的站内路径,
    /// 限制为已知路由前缀下的相对路径不影响正常业务。
    ///
    /// ## 拒绝规则(与 H5 `shared/utils/auth-return.ts` 的校验保持一致)
    /// - 含反斜杠 `\`: 浏览器把 `/\` 视作 `//`(等价于 `//evil.com` 外链), 必须整体拒绝
    /// - 以 `//` 开头或含 `://`: 协议地址 / 协议相对地址
    /// - 不以 `/` 开头: 站内相对路径必须以单个 `/` 起头
    /// - 首段路径不属于 [RETURN_PATH_PREFIXES]: 防任意站内路径被当作跳板
    private String validateReturnPath(String returnPath) {
        if (StrUtil.isBlank(returnPath)) {
            return null;
        }
        // 浏览器把 "/\" 视作 "//"(协议相对地址), 含反斜杠一律拒绝
        if (returnPath.contains("\\")) {
            // 网关: 授权回跳地址不允许外链
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.returnPathExternalDenied");
        }
        // "//" 与 协议(http://、https://) 视为外链, 拒绝
        if (returnPath.contains("://") || !returnPath.startsWith("/") || returnPath.startsWith("//")) {
            // 网关: 授权回跳地址不允许外链
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.returnPathExternalDenied");
        }
        // 仅允许网关 H5 已知业务路由(cashier/aggregate/h)下的路径
        String firstSegment = returnPath.substring(1).split("[/?#]", 2)[0];
        if (!RETURN_PATH_PREFIXES.contains(firstSegment)) {
            // 网关: 授权回跳地址不合法
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.returnPathInvalid");
        }
        return returnPath;
    }
}
