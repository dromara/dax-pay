package cn.daxpay.open.payment.trade.runtime.service.pay.normal;

import cn.daxpay.open.platform.capability.sensitiveword.enums.SensitiveWordSceneEnum;
import cn.daxpay.open.platform.capability.sensitiveword.service.SensitiveWordCheckService;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.common.spring.util.WebServletUtil;
import cn.daxpay.open.platform.core.enums.pay.trade.TradeSourceEnum;
import cn.daxpay.open.payment.device.terminal.service.TerminalResolveService;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.common.util.PayBarCodeUtil;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayOrderGuard;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.trade.runtime.bo.NormalPayExecutionResult;
import cn.daxpay.open.payment.trade.runtime.bo.PayEntryInput;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayRiskAssistService;
import cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.route.service.model.RouteSnapshot;
import cn.daxpay.open.payment.route.service.runtime.PayRouteService;
import cn.daxpay.open.payment.strategy.pay.AbsNormalPayStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.unipay.param.trade.pay.GoodsDetail;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.unipay.param.trade.pay.TerminalInfo;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPayResult;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/// # 普通支付服务
///
@Slf4j
@Service
@RequiredArgsConstructor
public class NormalPayService {

    private final NormalPayAssistService payAssistService;
    private final NormalShortSync shortSync;
    private final PayUniHandleService payUniHandleService;
    private final LockExecutor lockExecutor;
    private final PayOrderGuard payOrderGuard;
    private final PayRouteService payRouteService;
    private final MerchantContextLoader merchantContextLoader;
    private final SensitiveWordCheckService sensitiveWordCheckService;
    private final PayRiskAssistService payRiskAssistService;
    private final TerminalResolveService terminalResolveService;
    /// 普通支付容器(重入预读原单已落定的通道路由快照)
    private final NormalPayOrderManager normalPayOrderManager;

    /// 自注入，保证 [NormalPayService#paySuccess] 走 Spring 事务代理
    @Lazy
    private final NormalPayService self;

    /// 支付入口(对外, 返回契约响应)
    ///
    /// 商户主动下单口径(开放 API/商户收银台/易支付协议)。
    public NormalPayResult pay(NormalPayParam payParam) {
        return payInternal(payParam, PayEntryInput.EMPTY).getResult();
    }

    /// 支付入口(顾客侧下单: 码牌扫码)
    ///
    /// @param entry 支付入口内部输入(交易来源/码牌编码), 由服务端入口构造
    public NormalPayResult payByCustomer(NormalPayParam payParam, PayEntryInput entry) {
        return payInternal(payParam, entry).getResult();
    }

    /// 支付入口(内部, 附带容器 ID 供易支付等插件回写关联字段)
    ///
    /// @param entry 支付入口内部输入(交易来源/码牌编码), 由服务端入口构造
    public NormalPayExecutionResult payInternal(NormalPayParam payParam, PayEntryInput entry) {
        // 客户端IP兜底: 商户未传时从当前HTTP请求提取, 供通道 location_info 等场景使用
        if (StrUtil.isBlank(payParam.getClientIp())) {
            payParam.setClientIp(WebServletUtil.getClientIp());
        }
        // 敏感词：支付标题/描述/商品名（开放 API 不走 Spring @Validated 注解注入）
        this.assertSensitiveWordClean(payParam);
        payAssistService.validationExpiredTime(payParam.getExpiredTime());
        String bizOrderNo = payParam.getBizOrderNo();
        // 发起锁按商户隔离(幂等唯一键为 mchNo+bizOrderNo), 不同商户同单号不互相争锁;
        // 锁租期 60s 覆盖通道 HTTP 超时(40s), 等待 3s 让并发同号请求排队而非立即失败;
        // 原 10s 默认值在慢通道下会提前释放, 导致同号请求重入并发调通道
        return lockExecutor.execute(
                TradeLockKeys.pay(payParam.getMchNo(), bizOrderNo),
                TradeLockKeys.LONG_EXPIRE, TradeLockKeys.LONG_WAIT,
                () -> this.payHandle(payParam, entry),
                // 交易处理中(20043): 同号并发请求锁等待超时, 语义化告知勿重复发起
                () -> new BizInfoException(PayErrorCode.TRADE_PROCESSING, "pay.error.pay.processing")
        );
    }

    /// 校验支付展示类文本敏感词
    private void assertSensitiveWordClean(NormalPayParam payParam) {
        if (Objects.isNull(payParam)) {
            return;
        }
        sensitiveWordCheckService.assertClean(payParam.getTitle(), SensitiveWordSceneEnum.PAY_TITLE);
        sensitiveWordCheckService.assertClean(payParam.getDescription(), SensitiveWordSceneEnum.PAY_DESCRIPTION);
        if (CollUtil.isEmpty(payParam.getGoodsDetail())) {
            return;
        }
        for (GoodsDetail goods : payParam.getGoodsDetail()) {
            if (Objects.isNull(goods)) {
                continue;
            }
            sensitiveWordCheckService.assertClean(goods.getGoodsName(), SensitiveWordSceneEnum.GOODS_NAME);
            sensitiveWordCheckService.assertClean(goods.getDescription(), SensitiveWordSceneEnum.GOODS_DESCRIPTION);
        }
    }

    /// 支付操作
    /// 拆分为多阶段: 1.应用解析与校验 2.付款码识别 3.通道路由 4.通道预处理 5.风控 6.建单 7.发起支付 8.成功后处理
    ///
    /// @param entry 支付入口内部输入(交易来源/码牌编码), 由服务端入口构造
    public NormalPayExecutionResult payHandle(NormalPayParam payParam, PayEntryInput entry) {
        // 应用解析: 空则取商户默认应用, 校验启用与归属, 回填到 payParam
        var mchApp = merchantContextLoader.resolveApp(payParam.getMchNo(), payParam.getAppId());
        payParam.setAppId(mchApp.getAppId());
        // 付款码: 显式自动识别(autoBarcode/auto_barcode)或 method 空 + authCode 时按前缀回填分钱包 method, 再走路由
        this.resolveBarcodeMethodIfNeeded(payParam);
        // 幂等重入路由快照: 预读原单(与 findAndCheckOrder 同口径), 首次下单已落定的通道商户/能力用于路由,
        // 避免重试时重新选路把结果回填进 payParam 后与第一笔的通道商户不一致;
        // 预读只读, 不写入订单实体, 原单状态校验与金额比对仍由 findAndCheckOrder 按既有语义完成
        var original = normalPayOrderManager.findByBizOrderNoAndMch(payParam.getBizOrderNo(), payParam.getMchNo());
        original.ifPresent(order -> checkReplayRequest(order, payParam));
        RouteSnapshot snapshot = original
                .map(order -> new RouteSnapshot(order.getChannelMchNo(), order.getCapability()))
                .orElse(null);
        // 路由解析：快照优先(重入沿用原单)，直接指定(已传 channelMchNo)优先，否则按 appId+method 跟随通道路由匹配
        payRouteService.resolve(payParam, snapshot);
        // 付款码族必填: method 经路由/直接指定落定后校验, 空码在建单前拦截(纯参数问题不产生失败单)
        PayBarCodeUtil.validateAuthCodeRequired(payParam.getMethod(), payParam.getAuthCode());
        // 终端校验与通道侧终端号解析: 路由落定(channelMchNo 就绪)后执行, 建单前拦截无效终端号
        this.resolveTerminalIfNeeded(payParam);
        var payStrategy = PaymentStrategyFactory.createByProduct(payParam.getProduct(), AbsNormalPayStrategy.class);
        // 支付前处理: 校验与通道配置组装(只依赖请求参数), 含微信 channelAppId 回填; 失败直接抛出不持久化
        var context = new PayStrategyContext().setPayParam(payParam);
        prepareAppSnapshot(context, original.orElse(null));
        payStrategy.doBeforePay(context);
        // 风控前置: 须在 doBeforePay 之后, 微信 openId 名单依赖已回填的 channelAppId 精确匹配
        payRiskAssistService.checkBeforePay(payParam, this.resolveRiskScene(entry));
        // 查询已有订单并校验，结果填充到 context
        payAssistService.findAndCheckOrder(payParam.getBizOrderNo(), context);
        // 已拉起支付则返回缓存的支付参数(payBody 仅在容器)
        if (Objects.nonNull(context.getNormalOrder())
                && StrUtil.isNotBlank(context.getNormalOrder().getPayBody())
                && Objects.nonNull(context.getTrade())) {
            return new NormalPayExecutionResult()
                    .setResult(payAssistService.buildResult(context.getTrade(), context.getNormalOrder()))
                    .setContainerId(context.getNormalOrder().getId());
        }
        // 订单不存在则新建（填充 context）
        boolean created = context.getTrade() == null;
        if (created) {
            payAssistService.createOrder(payParam, entry, context);
        }
        // 过期时间以容器为准回填: 新建单 createOrder 已对 null 兜底默认30分钟、幂等重入沿用已有单的值,
        // 保证 doPay 上送通道的 time_expire 与本地容器时效一致(通道侧自动过期, 避免本地已关但通道可付的窗口)
        if (Objects.nonNull(context.getNormalOrder())) {
            payParam.setExpiredTime(context.getNormalOrder().getExpiredTime());
        }
        return payOrderGuard.submit(context.getTrade(), created, trade -> executePayment(context, trade, payStrategy));
    }

    private NormalPayExecutionResult executePayment(PayStrategyContext context, PayTrade trade,
                                                    AbsNormalPayStrategy payStrategy) {
        context.setTrade(trade);
        // 支付操作, 失败标记 trade 为 FAIL 并持久化
        PayTradeResultBo result;
        try {
            result = payStrategy.doPay(context);
        } catch (ChannelResultUnknownException e) {
            // 通道结果未知(网络超时/USER_PAYING/authCode 已使用等): 保持 PROCESSING, 交由定时同步纠正,
            // 避免误判 FAIL 导致"资金已动但订单失败"悬挂; 仅记录错误信息到容器, 不改资金态/不通知
            log.warn("通道结果未知, 保持处理中交由同步纠正: tradeNo={}", trade.getTradeNo(), e);
            shortSync.schedule(trade.getTradeNo());
            payAssistService.recordPayError(context, BizErrorMessageUtil.resolveDetail(e));
            throw e;
        } catch (Exception e) {
            log.error("支付出现异常", e);
            trade.setStatus(PayFundStatusEnum.FAIL.getCode());
            // 失败文案按固定中文解析并结构化留存 key/args, 查询时按请求语言重译
            payUniHandleService.payFail(trade, BizErrorMessageUtil.resolveDetail(e));
            throw e;
        }
        // 事后风控在 payAfterHandel(SUCCESS) 内统一补录
        var execution = self.paySuccess(trade, result);
        // 等待用户主动支付的二维码、网页等正常发起状态无需短周期轮询
        // 已由回调或关单推进到终态时，无需再投递付款码补查。
        boolean processing = PayFundStatusEnum.PROCESSING.getCode().equals(execution.getResult().getFundStatus());
        if (processing && result.isComplete()) {
            shortSync.schedule(trade.getTradeNo());
        } else {
            shortSync.scheduleBarcode(trade.getTradeNo(), context.getPayParam().getMethod(), !processing);
        }
        return execution;
    }

    /// 在路由快照覆盖入参前校验本次显式请求，拉起参数只能由原付款用户复用。
    private void checkReplayRequest(NormalPayOrder order, NormalPayParam param) {
        PayOrderGuard.checkBuyer(order.getMethod(), order.getPayBodyType(), order.getOpenid(), param.getOpenId());
        if (StrUtil.isNotBlank(param.getChannelMchNo()) && !Objects.equals(param.getChannelMchNo(), order.getChannelMchNo())) {
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.cashier.bizOrderChannelMchMismatch");
        }
        if (StrUtil.isNotBlank(param.getCapability()) && !Objects.equals(param.getCapability(), order.getCapability())) {
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.cashier.bizOrderCapabilityMismatch");
        }
        if ((StrUtil.isNotBlank(param.getProduct()) && !Objects.equals(param.getProduct(), order.getProduct()))
                || (param.getAllocation() != null && !Objects.equals(param.getAllocation(), order.getAllocation()))) {
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.gateway.channelLocked");
        }
    }

    /// 付款码处理: 显式自动识别开关/虚拟方式校验 + method 回填/一致性校验
    ///
    /// 三条入口语义:
    /// - `autoBarcode=true` 或 method 传 `auto_barcode`: 显式自动识别, 可选通道商户号,
    ///   不可同时指定具体 method;
    /// - method 空 + authCode 有值: 隐式识别(历史行为, 保持兼容);
    /// - method 有值 + authCode 有值: 分钱包方式校验前缀一致, 非付款码方式直接拒绝。
    /// 包内可见供单测直调([NormalPayAutoBarcodeTest])。
    void resolveBarcodeMethodIfNeeded(NormalPayParam payParam) {
        if (Boolean.TRUE.equals(payParam.getAutoBarcode())
                || PayMethodEnum.AUTO_BARCODE.getCode().equals(payParam.getMethod())) {
            this.resolveAutoBarcodeMethod(payParam);
            return;
        }
        String authCode = payParam.getAuthCode();
        if (StrUtil.isBlank(authCode)) {
            return;
        }
        if (StrUtil.isBlank(payParam.getMethod())) {
            fillBarcodeMethod(payParam, authCode);
            return;
        }
        PayBarCodeUtil.validateMethodMatchesAuthCode(payParam.getMethod(), authCode);
    }

    /// 显式自动识别付款码: 互斥与必填校验后, 按前缀回填分钱包付款码方式
    ///
    /// 自动识别可跟随通道路由，也可指定通道商户；
    /// 与具体 method 互斥, 避免调用方同时声明两种意图时出现「以谁为准」的歧义。
    private void resolveAutoBarcodeMethod(NormalPayParam payParam) {
        String method = payParam.getMethod();
        if (StrUtil.isNotBlank(method) && !PayMethodEnum.AUTO_BARCODE.getCode().equals(method)) {
            // 支付: 自动识别付款码与支付方式互斥
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.barcode.autoMethodConflict");
        }
        String authCode = payParam.getAuthCode();
        if (StrUtil.isBlank(authCode)) {
            // 支付: 自动识别缺少付款码
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "pay.error.barcode.autoAuthCodeRequired");
        }
        fillBarcodeMethod(payParam, authCode);
    }

    /// 仅在直接指定且能力为空时补齐同码能力；显式能力交给路由层校验
    private void fillBarcodeMethod(NormalPayParam payParam, String authCode) {
        String method = PayBarCodeUtil.resolveMethodCode(authCode);
        payParam.setMethod(method);
        if (StrUtil.isNotBlank(payParam.getChannelMchNo()) && StrUtil.isBlank(payParam.getCapability())) {
            payParam.setCapability(method);
        }
    }

    /// 终端校验与通道侧终端号解析
    ///
    /// 上送终端号时: 先校验商户终端(存在/归属/启用, 失败拦截下单, 不会建单),
    /// 再按绑定关系解析通道侧终端号回填到 [TerminalInfo#getResolvedOutTerminalNo] 供建单落库
    /// (宽松策略, 解析不到按无报备继续)。
    ///
    /// 未上送终端号但携带门店号时: 先按 (mchNo, storeNo) 查门店默认终端回落补齐终端号
    /// (回落值是服务端查出的可信值, 后续校验自然通过); 未配置默认终端维持无终端号放行
    /// (存量调用路径零影响)。已显式传终端号的路径行为不变。
    private void resolveTerminalIfNeeded(NormalPayParam payParam) {
        TerminalInfo terminal = payParam.getTerminal();
        if (Objects.isNull(terminal)) {
            return;
        }
        // 门店默认终端回落: 只认请求显式携带的门店号(不用建单侧解析后的默认门店)
        if (StrUtil.isBlank(terminal.getTerminalNo()) && StrUtil.isNotBlank(terminal.getStoreNo())) {
            String defaultTerminalNo = terminalResolveService.resolveDefaultTerminalNo(
                    payParam.getMchNo(), terminal.getStoreNo());
            if (StrUtil.isNotBlank(defaultTerminalNo)) {
                terminal.setTerminalNo(defaultTerminalNo);
            }
        }
        if (StrUtil.isBlank(terminal.getTerminalNo())) {
            // 未上送终端且无默认终端: 一律放行(存量客户端不传号零影响)
            return;
        }
        String terminalNo = terminal.getTerminalNo();
        // 商户终端存在性/归属/启用校验: 失败拦截下单
        terminalResolveService.validateTerminal(terminalNo, payParam.getMchNo());
        // 通道侧终端号解析: 宽松策略, 解析不到返回 null 按无报备继续
        String outTerminalNo = terminalResolveService.resolveOutTerminalNo(terminalNo, payParam.getChannelMchNo());
        terminal.setResolvedOutTerminalNo(outTerminalNo);
    }

    /// 支付成功后操作
    @Transactional(rollbackFor = Exception.class)
    public NormalPayExecutionResult paySuccess(PayTrade trade, PayTradeResultBo result) {
        // 回执与 payBody 写容器, 由 payAfterHandel 统一处理（含事后风控补录）
        PayTrade current = payUniHandleService.payAfterHandel(trade, result);
        return new NormalPayExecutionResult()
                .setResult(payAssistService.buildResult(current))
                .setContainerId(current.getContainerId());
    }

    /// 按交易来源派生风控场景（与 PayRiskHitSceneEnum 编码对齐）：
    /// 码牌(cashier_code)→code；其余 API 直连→api
    private String resolveRiskScene(PayEntryInput entry) {
        String source = Objects.nonNull(entry) ? entry.source() : null;
        if (StrUtil.isNotBlank(source) && TradeSourceEnum.CASHIER_CODE.getCode().equals(source)) {
            return "code";
        }
        return "api";
    }

    /// 保留商户请求和实际应用两个来源，避免续付重新按当前绑定选择应用。
    static void prepareAppSnapshot(PayStrategyContext context, NormalPayOrder original) {
        var param = context.getPayParam();
        String requested = StrUtil.blankToDefault(param.getChannelAppId(), "");
        if (original == null) {
            context.setRequestChannelAppId(requested);
            return;
        }
        String saved = original.getRequestChannelAppId();
        if (!requested.isEmpty() && !Objects.equals(requested, saved)) {
            // 同一商户订单号不能更换通道应用
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.gateway.channelAppMismatch");
        }
        context.restoreApps(original.getRequestChannelAppId(), original.getChannelAppId(),
                original.getSpAppId(), original.getSubAppId());
    }
}
