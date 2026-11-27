package cn.daxpay.open.payment.unipay.client.service;

import cn.daxpay.open.payment.auth.UnifiedAuthService;
import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.util.PayMethodOpenIdSupport;
import cn.daxpay.open.payment.device.enums.QrCodeAmountTypeEnum;
import cn.daxpay.open.payment.device.enums.QrCodeProgramTypeEnum;
import cn.daxpay.open.payment.device.enums.QrCodeStatusEnum;
import cn.daxpay.open.payment.device.qrcode.dao.DeviceQrCodeManager;
import cn.daxpay.open.payment.device.qrcode.entity.DeviceQrCode;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.dao.info.MerchantInfoManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.payment.merchant.enums.ClientEnvEnum;
import cn.daxpay.open.payment.merchant.enums.ClientRuntimeEnum;
import cn.daxpay.open.payment.merchant.enums.CodePayFormEnum;
import cn.daxpay.open.payment.merchant.service.config.MchProductAuthService;
import cn.daxpay.open.payment.merchant.service.gateway.GatewayPayConfigResolveService;
import cn.daxpay.open.payment.route.service.model.RouteSnapshot;
import cn.daxpay.open.payment.route.service.runtime.PayRouteService;
import cn.daxpay.open.payment.strategy.risk.PayRiskChecker;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.CashierAuthService;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.support.GatewayRoutePinStore;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayService;
import cn.daxpay.open.payment.unipay.client.result.CodePayInfoResult;
import cn.daxpay.open.payment.unipay.client.result.CodePayOrderStatusResult;
import cn.daxpay.open.payment.unipay.param.assist.GenerateAuthUrlParam;
import cn.daxpay.open.payment.unipay.param.device.CodePayAuthUrlParam;
import cn.daxpay.open.payment.unipay.param.device.CodePayMiniAuthParam;
import cn.daxpay.open.payment.unipay.param.device.CodePayParam;
import cn.daxpay.open.payment.unipay.param.gateway.CashierAuthParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.TerminalInfo;
import cn.daxpay.open.payment.unipay.result.assist.AuthResult;
import cn.daxpay.open.payment.unipay.result.assist.AuthUrlResult;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPayResult;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.payment.douyin.facade.DouyinAppFacade;
import cn.daxpay.open.payment.douyin.facade.DyAppView;
import cn.daxpay.open.platform.common.spring.util.WebServletUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.trade.TradeSourceEnum;
import cn.daxpay.open.platform.core.enums.unipay.ChannelAuthTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import cn.daxpay.open.platform.core.util.TradeNoGenerateUtil;
import cn.daxpay.open.platform.system.enums.PayRiskOpenIdLevelEnum;
import cn.daxpay.open.platform.system.service.config.security.PlatformSecurityConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import java.util.Objects;

/// # 码牌支付编排(公开/H5/小程序侧)
///
/// - 查询: 按编码返回脱敏码牌信息(含 programType / needOpenId); mini 牌按请求 runtime 解析策略形态
/// - 授权: 按码牌解析商户与策略后生成 OAuth 链接, returnPath 指向分端页
/// - 支付: 读**码牌支付策略**解析 method(不读聚合配置); payForm 由 programType 映射(runtime 强校验一致)
/// - 状态: 按 orderNo 查询 cashier_code 来源订单脱敏状态
@Slf4j
@Service
@RequiredArgsConstructor
public class CodePayAssistService {

    private final DeviceQrCodeManager deviceQrCodeManager;
    private final MerchantInfoManager merchantInfoManager;
    private final MerchantContextLoader merchantContextLoader;
    private final GatewayPayConfigResolveService gatewayPayConfigResolveService;
    /// 收银台小程序认证服务(码牌小程序同步换 openId 复用此能力层)
    private final CashierAuthService cashierAuthService;
    private final NormalPayService normalPayService;
    private final PayRouteService payRouteService;
    private final UnifiedAuthService unifiedAuthService;
    private final NormalPayOrderManager normalPayOrderManager;
    /// 风控检查器（可选 SPI：用于判断是否存在 openId 黑名单, 决定是否触发强制 OAuth）
    private final ObjectProvider<PayRiskChecker> payRiskCheckerProvider;
    /// 平台安全配置（读取用户标识拦截级别, 决定 NORMAL 模式下不触发强制 OAuth）
    private final PlatformSecurityConfigService platformSecurityConfigService;
    private final WxAppFacade wxAppFacade;
    private final DouyinAppFacade douyinAppFacade;
    /// 商户支付产品授权(运行时保守口径: 仅显式封禁拒绝, 配置缺失放行)
    private final MchProductAuthService mchProductAuthService;
    private final ChannelMerchantManager channelMerchantManager;
    /// 路由钉住存储(授权阶段选定的通道商户/能力, 下单沿用)
    private final GatewayRoutePinStore gatewayRoutePinStore;

    /// 根据码牌编码查询支付信息(公开接口, 脱敏返回)
    ///
    /// @param clientEnv 可选; 传入时解析策略 method 并填充 needOpenId
    /// @param runtime 可选运行形态(mini/h5); 小程序端必传, 缺省按码牌 programType 解析(向后兼容)
    public CodePayInfoResult getByCode(String code, String clientEnv, String runtime) {
        DeviceQrCode entity = this.loadEnabledAssigned(code);
        // 忽略租户查商户: 公开 H5 无商户上下文; 仅取展示名, 不回 mchNo
        MerchantInfo merchant = merchantInfoManager.findByMchNoNotTenant(entity.getMchNo())
                // 码牌: 码牌关联的商户不存在
                .orElseThrow(() -> new DataNotExistException("error.device.qrcode.mchNotFound"));
        // 展示优先简称, 空则回退全称
        String mchShortName = StrUtil.blankToDefault(merchant.getMchShortName(), merchant.getMchName());
        CodePayInfoResult result = new CodePayInfoResult()
                .setCode(entity.getCode())
                .setName(entity.getName())
                .setMchShortName(mchShortName)
                .setAmountType(entity.getAmountType())
                .setFixedAmount(entity.getFixedAmount())
                .setProgramType(entity.getProgramType());
        if (StrUtil.isNotBlank(clientEnv)) {
            try {
                ClientEnvEnum env = ClientEnvEnum.findByCode(clientEnv);
                String method = this.resolveMethod(entity, clientEnv, runtime);
                // openId 触发判定: 业务必需(JSAPI/MINI) 或 存在 openId 黑名单且当前环境可 OAuth
                result.setNeedOpenId(this.resolveNeedOpenId(method, env));
            } catch (Exception e) {
                // 策略未配置等: 不误强制授权(false)；支付时会因策略失败再报错
                log.warn("码牌 needOpenId 解析失败 code={} clientEnv={} runtime={}: {}", code, clientEnv, runtime, e.getMessage());
                result.setNeedOpenId(false);
            }
        }
        return result;
    }

    /// 码牌小程序认证: 用 authCode 同步换 openId/userId
    ///
    /// 先按 `code` 校验码牌(启用且已分配商户, 防越权探测), 再委托 [CashierAuthService#auth]
    /// 按通道换取用户标识。配置来源为平台级收银台小程序(pay_platform_mobile_app, appType=cashier),
    /// 与码牌商户解耦, 与收银台小程序共用同一套 jscode2session 能力层。
    ///
    /// 区别于 H5 码牌授权([#generateAuthUrl]): H5 走 OAuth 异步跳转, 小程序走同步直返。
    public AuthResult miniAuth(CodePayMiniAuthParam param) {
        // 校验码牌启用且已分配商户(防越权探测, 不解析策略)
        this.loadEnabledAssigned(param.getCode());
        // 委托收银台小程序认证服务按通道换 openId/userId
        CashierAuthParam authParam = new CashierAuthParam();
        authParam.setChannel(param.getChannel());
        authParam.setAuthCode(param.getAuthCode());
        authParam.setAnonymousCode(param.getAnonymousCode());
        return cashierAuthService.auth(authParam);
    }

    /// 码牌发起支付: 普通订单 + source=cashier_code; 策略仅读码牌配置
    public NormalPayResult pay(CodePayParam param) {
        var entity = this.loadEnabledAssigned(param.getCode());
        merchantContextLoader.initMch(entity.getMchNo());
        // 门店感知应用解析: 码牌未指定应用时取码牌门店的默认应用(必须传码牌显式 storeNo, 不能用解析后的默认门店)
        var mchApp = merchantContextLoader.resolveApp(entity.getMchNo(), entity.getAppId(), entity.getStoreNo());
        // 获取金额
        long amount = this.resolveAmount(entity, param.getAmount());
        ClientEnvEnum clientEnv = ClientEnvEnum.findByCode(param.getClientEnv());
        if (clientEnv == ClientEnvEnum.BROWSER) {
            // 码牌: 当前打开环境不支持码牌支付, 请使用微信/支付宝等扫码
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.clientEnvNotSupport");
        }

        // 策略形态由码牌 programType 决定, 不信任客户端擅自换形态
        CodePayFormEnum payForm = CodePayFormEnum.fromProgramType(entity.getProgramType());
        validateRuntimeMatchesPayForm(param.getRuntime(), payForm);

        var resolved = gatewayPayConfigResolveService.resolveRequired(mchApp.getAppId(), clientEnv, payForm);
        // 路由快照: 沿用授权阶段钉住的通道商户/能力(码牌编码为 key, 支付方式为 field), 避免下单重新选路与授权不一致
        RouteSnapshot pinned = gatewayRoutePinStore.get(entity.getCode(), resolved.method()).orElse(null);
        // JSAPI/MINI 必须已在授权回跳页换好 openId，支付只带 openId、禁止支付时再换 code
        if (PayMethodOpenIdSupport.needsOpenId(resolved.method()) && StrUtil.isBlank(param.getOpenId())) {
            // 码牌: 当前支付方式需要 openId, 请先完成授权
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.openIdRequired");
        }

        String codeName = StrUtil.blankToDefault(entity.getName(), entity.getCode());
        String amountYuan = String.format("%.2f", amount / 100.0);
        String title = StrUtil.format("{} 码牌收款: {}元", codeName, amountYuan);

        NormalPayParam payParam = new NormalPayParam();
        payParam.setMchNo(entity.getMchNo());
        payParam.setAppId(mchApp.getAppId());
        payParam.setBizOrderNo(TradeNoGenerateUtil.order());
        payParam.setTitle(title);
        payParam.setDescription(param.getDescription());
        payParam.setAmount(amount);
        payParam.setMethod(resolved.method());
        payParam.setChannelMchNo(pinned != null ? pinned.channelMchNo() : resolved.channelMchNo());
        payParam.setCapability(pinned != null
                ? StrUtil.blankToDefault(pinned.capability(), resolved.capability())
                : resolved.capability());
        payParam.setOpenId(param.getOpenId());
        payParam.setClientIp(WebServletUtil.getClientIp());
        payParam.setSource(TradeSourceEnum.CASHIER_CODE.getCode());
        // 码牌编码: 内部字段, 落普通订单容器供来源审计/详情展示
        payParam.setQrCode(entity.getCode());
        // 应用默认分账开关: 透传分账标识(产品不支持分账时由下单链路降级普通收款, 不阻断支付)
        payParam.setAllocation(mchApp.isAllocation());
        // 门店: 码牌显式 storeNo 优先; 空则由下单侧 resolve 默认门店, 仍注入 terminal 便于统一路径
        // 此处只传码牌上的显式值(可空), NormalPayAssistService 再 resolveStoreNo
        TerminalInfo terminal = new TerminalInfo();
        terminal.setStoreNo(entity.getStoreNo());
        payParam.setTerminal(terminal);

        // 顾客扫码下单: 每次扫码均为新建交易, 先按保守口径校验商户产品封禁; 校验通过走后顾客侧入口
        // (payByCustomer 自身不再校验, 避免平台封禁动作阻断顾客在途支付)
        // 校验对象为实际使用的通道商户(优先取钉住快照), 与其资金来源一致
        this.assertProductRuntimeAllowed(entity.getMchNo(), payParam.getChannelMchNo(), null);
        return normalPayService.payByCustomer(payParam);
    }

    /// 运行时产品封禁校验(保守口径: 仅显式封禁拒绝, 配置缺失放行)
    ///
    /// 产品优先取入参显式值; 为空时按码牌策略选定的通道商户反推(与 [cn.daxpay.open.payment.route.service.runtime.PayRouteService#resolve]
    /// 直接指定路径的产品取数同源), 仍无法确定则跳过, 由路由/策略层按既有语义报错。
    private void assertProductRuntimeAllowed(String mchNo, String channelMchNo, String product) {
        String resolvedProduct = product;
        if (StrUtil.isBlank(resolvedProduct) && StrUtil.isNotBlank(channelMchNo)) {
            resolvedProduct = channelMerchantManager.findByChannelMchNo(channelMchNo)
                    .map(ChannelMerchant::getProduct)
                    .orElse(null);
        }
        ProductEnum productEnum = ProductEnum.findByCodeOrNull(resolvedProduct);
        if (Objects.isNull(productEnum)) {
            return;
        }
        mchProductAuthService.assertRuntimeAllowed(mchNo, productEnum.getChannel(), productEnum.getCode());
    }

    /// 生成码牌 OAuth 授权链接(公开, 按码牌解析商户/策略/路由)
    ///
    /// 仅 needOpenId 的 method 应调用；回跳落地页立即 code→openId，非支付时再换。
    public AuthUrlResult generateAuthUrl(CodePayAuthUrlParam param) {
        DeviceQrCode entity = this.loadEnabledAssigned(param.getCode());
        merchantContextLoader.initMch(entity.getMchNo());
        // 门店感知应用解析: 码牌未指定应用时取码牌门店的默认应用(与支付链路同源, 防 openId 与 channelAppId 不同域)
        var mchApp = merchantContextLoader.resolveApp(entity.getMchNo(), entity.getAppId(), entity.getStoreNo());

        ClientEnvEnum clientEnv = ClientEnvEnum.findByCode(param.getClientEnv());
        if (clientEnv == ClientEnvEnum.BROWSER) {
            // 码牌: 当前打开环境不支持码牌支付, 请使用微信/支付宝等扫码
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.clientEnvNotSupport");
        }
        CodePayFormEnum payForm = CodePayFormEnum.fromProgramType(entity.getProgramType());
        var resolved = gatewayPayConfigResolveService.resolveRequired(mchApp.getAppId(), clientEnv, payForm);
        if (!PayMethodOpenIdSupport.canAcquireOpenId(resolved.method(), clientEnv)) {
            // 当前支付方式/环境无法走 OAuth（付款码/APP/PC/外部浏览器/union_pay 一期）
            // 码牌: 当前支付方式/环境不需要授权
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.authNotRequired");
        }

        // 跟随支付同路径路由, 拿到 product/channelMchNo/capability 供通道认证
        NormalPayParam routeParam = new NormalPayParam();
        routeParam.setMchNo(entity.getMchNo());
        routeParam.setAppId(mchApp.getAppId());
        routeParam.setMethod(resolved.method());
        routeParam.setChannelMchNo(resolved.channelMchNo());
        routeParam.setCapability(resolved.capability());
        payRouteService.resolve(routeParam);
        // 钉住本次选路结果, 供下单入口沿用(码牌无订单号, 以码牌编码为 key, 支付方式为 field)
        gatewayRoutePinStore.put(entity.getCode(), routeParam.getMethod(),
                new RouteSnapshot(routeParam.getChannelMchNo(), routeParam.getCapability()),
                GatewayRoutePinStore.DEFAULT_TTL);

        String returnPath = this.buildReturnPath(clientEnv, entity.getCode());
        String authType = this.mapAuthType(clientEnv);
        GenerateAuthUrlParam authParam = new GenerateAuthUrlParam();
        authParam.setMchNo(entity.getMchNo());
        authParam.setAppId(mchApp.getAppId());
        authParam.setChannelMchNo(routeParam.getChannelMchNo());
        authParam.setAuthType(authType);
        // 通道认证: 入口层 resolve 选定应用, 把档位+主键塞入 param 供策略查密钥
        if (ChannelAuthTypeEnum.WECHAT.getCode().equals(authType)) {
            WxAppView app = wxAppFacade.resolve(
                    entity.getMchNo(), routeParam.getChannelMchNo(),
                    routeParam.getCapability(), routeParam.getChannelAppId(), routeParam.getProduct());
            // 未登记应用透传视图无密钥档案, 平台承接的 OAuth 换不了 openid, 明确拦截
            if (app.id() == null) {
                throw new DataNotExistException("error.payment.wx.channelAppIdNotRegistered", app.wxAppId());
            }
            authParam.setAppScope(app.scope().getCode());
            authParam.setAppRefId(app.id());
        }
        else if (ChannelAuthTypeEnum.DOUYIN.getCode().equals(authType)) {
            // 抖音 H5 silent_auth 固定使用网站应用(web_app)
            DyAppView app = douyinAppFacade.resolveWebAppForH5Auth(
                    entity.getMchNo(), routeParam.getChannelMchNo(), routeParam.getChannelAppId());
            authParam.setAppScope(app.scope().getCode());
            authParam.setAppRefId(app.id());
        }
        authParam.setReturnPath(returnPath);
        return unifiedAuthService.generateAuthUrl(authParam);
    }

    /// 查询码牌订单状态(忽略租户; 仅 cashier_code 来源)
    ///
    /// 匿名调用只回状态(页面轮询用), 金额/标题等业务明细不回。
    public CodePayOrderStatusResult orderStatus(String orderNo) {
        if (StrUtil.isBlank(orderNo)) {
            // 参数校验: 订单号不能为空
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.orderNo.notBlank");
        }
        NormalPayOrder order = normalPayOrderManager.findByOrderNoNotTenant(orderNo)
                // 支付: 支付订单不存在
                .orElseThrow(() -> new DataNotExistException("pay.error.payOrderNotExist"));
        if (!TradeSourceEnum.CASHIER_CODE.getCode().equals(order.getSource())) {
            // 非码牌订单, 视为不存在防越权探测
            throw new DataNotExistException("pay.error.payOrderNotExist");
        }
        return new CodePayOrderStatusResult()
                .setOrderNo(order.getOrderNo())
                .setStatus(order.getStatus());
    }

    /// 请求 runtime 非空时须与 programType 映射的 payForm 一致
    private void validateRuntimeMatchesPayForm(String runtime, CodePayFormEnum payForm) {
        if (StrUtil.isBlank(runtime)) {
            return;
        }
        ClientRuntimeEnum reqRuntime;
        try {
            reqRuntime = ClientRuntimeEnum.findByCode(runtime);
        } catch (Exception e) {
            // 码牌: 码牌落地类型与运行形态不匹配
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.codeRuntimeMismatch");
        }
        boolean expectMini = payForm == CodePayFormEnum.MINI;
        boolean reqMini = reqRuntime == ClientRuntimeEnum.MINI;
        if (expectMini != reqMini) {
            // 码牌: 码牌落地类型与运行形态不匹配
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.gateway.codeRuntimeMismatch");
        }
    }

    /// 加载已启用且已分配商户的码牌实体
    ///
    /// - 查无记录 → DataNotExistException
    /// - 状态非 ENABLED → 码牌未启用
    /// - mchNo 为空 → 码牌未分配商户
    private DeviceQrCode loadEnabledAssigned(String code) {
        DeviceQrCode entity = deviceQrCodeManager.findByCode(code)
                // 码牌: 码牌不存在
                .orElseThrow(() -> new DataNotExistException("error.device.qrcode.notFound"));
        if (!QrCodeStatusEnum.ENABLED.getCode().equals(entity.getStatus())) {
            // 码牌: 码牌未启用
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.disabled");
        }
        if (StrUtil.isBlank(entity.getMchNo())) {
            // 码牌: 码牌未分配商户
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.notAssigned");
        }
        return entity;
    }

    /// 按码牌金额类型解析实际支付金额(分)
    ///
    /// - FIXED: 返回码牌固定金额(须 > 0)
    /// - 其他: 返回请求金额(须 > 0)
    private long resolveAmount(DeviceQrCode entity, Long requestAmount) {
        QrCodeAmountTypeEnum amountType = QrCodeAmountTypeEnum.findByCode(entity.getAmountType());
        if (amountType == QrCodeAmountTypeEnum.FIXED) {
            if (Objects.isNull(entity.getFixedAmount()) || entity.getFixedAmount() <= 0) {
                // 码牌: 固定金额必须大于0
                throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.fixedAmountInvalid");
            }
            return entity.getFixedAmount();
        }
        if (Objects.isNull(requestAmount) || requestAmount <= 0) {
            // 码牌: 金额必须大于0
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.amountRequired");
        }
        return requestAmount;
    }

    /// 解析码牌策略 method(供 needOpenId); payForm 推导与支付同规则(runtime 可选)
    private String resolveMethod(DeviceQrCode entity, String clientEnvCode, String runtime) {
        ClientEnvEnum clientEnv = ClientEnvEnum.findByCode(clientEnvCode);
        if (clientEnv == ClientEnvEnum.BROWSER) {
            // 码牌: 当前打开环境不支持码牌支付, 请使用微信/支付宝等扫码
            throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.clientEnvNotSupport");
        }
        merchantContextLoader.initMch(entity.getMchNo());
        // 门店感知应用解析: 与支付/授权链路同源(码牌未指定应用时取码牌门店的默认应用)
        var mchApp = merchantContextLoader.resolveApp(entity.getMchNo(), entity.getAppId(), entity.getStoreNo());
        CodePayFormEnum payForm = this.resolvePayForm(entity.getProgramType(), runtime);
        return gatewayPayConfigResolveService.resolveRequired(mchApp.getAppId(), clientEnv, payForm).method();
    }

    /// 码牌策略形态(payForm)推导(get-by-code 查询路径, 对齐 plus 语义)
    ///
    /// - h5 牌恒 H5(无前缀映射拉起方, 不存在小程序容器打开的场景, 忽略 runtime)
    /// - mini 牌带 runtime 时按真实容器映射: mini→MINI, h5→H5
    ///   (不就形态不匹配硬拦截, 形态由入口链路客观决定; 非法值由查询方 try/catch 兜底 needOpenId=false)
    /// - runtime 缺省按 programType 映射(open 现状缺省, 向后兼容; 小程序端恒传 runtime=mini)
    private CodePayFormEnum resolvePayForm(String programType, String runtime) {
        if (!QrCodeProgramTypeEnum.MINI_APP.getCode().equals(programType)) {
            return CodePayFormEnum.H5;
        }
        if (StrUtil.isBlank(runtime)) {
            return CodePayFormEnum.fromProgramType(programType);
        }
        return CodePayFormEnum.fromRuntime(ClientRuntimeEnum.findByCode(runtime));
    }

    /// openId 触发判定
    ///
    /// 1. JSAPI/MINI 类方式: 业务必需, 永远 true（与历史行为一致）
    /// 2. 主扫/H5 等免用户标识方式: 仅当用户标识拦截级别为 ENHANCED,
    ///    且存在用户标识黑名单且当前 clientEnv 可 OAuth 时 true,
    ///    实现用户标识黑名单在码牌场景的全局拦截
    private boolean resolveNeedOpenId(String method, ClientEnvEnum clientEnv) {
        if (PayMethodOpenIdSupport.needsOpenId(method)) {
            return true;
        }
        PayRiskChecker checker = payRiskCheckerProvider.getIfAvailable();
        if (Objects.isNull(checker) || !isEnhancedOpenIdLevel() || !checker.hasOpenIdBlacklist()) {
            return false;
        }
        return PayMethodOpenIdSupport.canAcquireOpenId(method, clientEnv);
    }

    /// 用户标识拦截级别是否为增强模式（NORMAL 时跳过强制 OAuth, 保留用户体验）
    private boolean isEnhancedOpenIdLevel() {
        String level = platformSecurityConfigService.getPaySecurityConfig().getRiskOpenIdLevel();
        return PayRiskOpenIdLevelEnum.ENHANCED.getCode().equals(level);
    }

    /// 分端页 returnPath: /h/wechat|{alipay}/:code?authed=1
    private String buildReturnPath(ClientEnvEnum clientEnv, String code) {
        String segment = switch (clientEnv) {
            case WECHAT -> "wechat";
            case ALIPAY -> "alipay";
            case UNION_PAY -> "union-pay";
            case DOUYIN -> "douyin";
            default -> {
                // 码牌: 不支持的客户端环境, 无法确定分端页
                throw new OperationFailException(CommonCode.FAIL_CODE, "error.device.qrcode.clientEnvNotSupport");
            }
        };
        return "/h/" + segment + "/" + code + "?authed=1";
    }

    /// 客户端环境映射为通道授权类型
    ///
    /// 支付宝/微信/抖音各对应其授权类型; 其他环境默认回退微信
    private String mapAuthType(ClientEnvEnum clientEnv) {
        return switch (clientEnv) {
            case ALIPAY -> ChannelAuthTypeEnum.ALIPAY.getCode();
            case WECHAT -> ChannelAuthTypeEnum.WECHAT.getCode();
            case DOUYIN -> ChannelAuthTypeEnum.DOUYIN.getCode();
            default -> ChannelAuthTypeEnum.WECHAT.getCode();
        };
    }
}
