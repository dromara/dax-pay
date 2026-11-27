package cn.daxpay.open.payment.strategy.pay;

import cn.daxpay.open.payment.common.util.PayMethodOpenIdSupport;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Set;

/// # 普通支付策略前置校验切面（建单前拦截）
///
/// 各通道支付策略均重写了 [AbsNormalPayStrategy#doBeforePay] 且都不调用基类实现，
/// 平台级、与通道无关的参数校验放在基类里不会被触发，故用切面统一织入，
/// 避免逐通道策略复制校验逻辑。
///
/// 当前承载的校验：
/// - JSAPI/小程序族支付方式必须携带买家标识 openId（原仅子应用通道服务校验，失败发生在建单之后会留失败单）
///
/// openId 校验按**通道**收窄：只有子应用支付服务本身要求 openId 的通道才在平台侧前置，
/// 托管型通道（支付宝直连把 jsapi 映射为托管收银台、银联商务托管、乐刷只上送 appid、云闪付一期无 OAuth）
/// 通道侧本就不收 openId，平台若一律强制会把可用链路挡掉。
///
/// 时序约束：该切点位于下单管线「通道路由之后、业务单创建之前」
/// （[cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalPayService#payHandle] 与
/// [cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayPayHandleService#handle] 均在建单前调用），
/// 校验不通过直接抛业务异常，不产生订单与资金凭证。
///
/// 只校验参数形态，不校验 openId 是否经平台认证：匿名入口的真实性校验由网关侧负责，
/// 开放 API 由商户自行传递真实标识。
@Aspect
@Component
public class NormalPayBeforePayAspect {

    /// 子应用支付服务确实要求 openId 的通道集合
    ///
    /// 口径来源: 各子应用 `pay()` 内对 openId 的必填校验——微信直连/服务商、抖音、海科融通、富友、
    /// 河马付(杉德)、斗拱/Adapay(汇付)、盛付通、随行付。其余通道不在此列：
    /// 支付宝直连不校验、银联商务把 jsapi 映射为托管收银台、乐刷只上送 appid、云闪付一期无 OAuth、拉卡拉未校验。
    private static final Set<String> OPEN_ID_REQUIRED_CHANNELS = Set.of(
            ChannelEnum.WECHAT.getCode(),
            ChannelEnum.DOUYIN.getCode(),
            ChannelEnum.HKRT_PAY.getCode(),
            ChannelEnum.FUYOU_PAY.getCode(),
            ChannelEnum.SAND_PAY.getCode(),
            ChannelEnum.HUIFU.getCode(),
            ChannelEnum.SHENG_PAY.getCode(),
            ChannelEnum.VBILL_PAY.getCode()
    );

    /// 拦截全部普通支付策略的支付前处理
    @Before("execution(* cn.daxpay.open.payment.strategy.pay.AbsNormalPayStrategy+.doBeforePay(..))")
    public void beforeDoBeforePay(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0 || !(args[0] instanceof PayStrategyContext context)) {
            return;
        }
        NormalPayParam payParam = context.getPayParam();
        // 防御性: 无支付参数的上下文不走下单参数校验(下单链路 payParam 必填)
        if (payParam == null) {
            return;
        }
        this.assertOpenIdPresent(context, payParam);
    }

    /// 校验需要买家标识的支付方式已传 openId
    ///
    /// method 在下单管线中由通道路由/能力反推落定；直接指定通道商户时 method 可空、只传能力，
    /// 故与 [PayMethodOpenIdSupport#needsOpenId] 的既有调用方（收银台/码牌/收款单）保持同一兜底口径：
    /// 先取请求参数上的方式，再回落到上下文/请求参数上的能力反推。
    private void assertOpenIdPresent(PayStrategyContext context, NormalPayParam payParam) {
        String method = StrUtil.blankToDefault(payParam.getMethod(),
                StrUtil.blankToDefault(context.getCapability(), payParam.getCapability()));
        // method 为空或未知方式不拦截（needsOpenId 对空/不可判定编码返回 false）
        if (!PayMethodOpenIdSupport.needsOpenId(method)) {
            return;
        }
        // 按通道收窄: 仅子应用本身要求 openId 的通道前置校验, 托管型通道(支付宝/银联商务/乐刷/云闪付等)不强制
        if (!channelRequiresOpenId(payParam.getProduct())) {
            return;
        }
        if (StrUtil.isNotBlank(payParam.getOpenId())) {
            return;
        }
        // 支付方式[{0}]需要买家标识(openId)，请先完成用户授权后重试
        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "pay.error.methodOpenIdRequired", method);
    }

    /// 当前产品所属通道是否属于「子应用要求 openId」的通道集合
    ///
    /// 产品未落定或编码不可识别时返回 false（不拦截），由通道路由与通道侧兜底。
    private static boolean channelRequiresOpenId(String productCode) {
        if (StrUtil.isBlank(productCode)) {
            return false;
        }
        try {
            ProductEnum product = ProductEnum.findByCode(productCode);
            return product != null && OPEN_ID_REQUIRED_CHANNELS.contains(product.getChannel());
        } catch (Exception e) {
            return false;
        }
    }
}
