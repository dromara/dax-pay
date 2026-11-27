package cn.daxpay.open.channel.leshua.strategy.pay;

import cn.daxpay.open.channel.leshua.client.credential.LeshuaSdkCredential;
import cn.daxpay.open.channel.leshua.service.isv.LeshuaIsvConfigAssembler;
import cn.daxpay.open.channel.leshua.service.payment.LeshuaPayService;
import cn.daxpay.open.payment.strategy.pay.AbsNormalPayStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 乐刷服务商支付策略
///
/// 乐刷支付(ProductEnum.LESHUA_PAY)下发起支付的具体执行策略。
/// 配置组装在 [#doBeforePay] 阶段完成(委托 [LeshuaIsvConfigAssembler]), 支付执行委托给 [LeshuaPayService]。
@Slf4j
@Service
@RequiredArgsConstructor
public class LeshuaPayStrategy extends AbsNormalPayStrategy {

    private final LeshuaPayService leshuaPayService;
    private final LeshuaIsvConfigAssembler leshuaIsvConfigAssembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.LESHUA_PAY;
    }

    /// 支付前预处理: 组装通道凭证写入上下文 → 严格解析微信应用
    /// 凭证缺失或微信应用未绑定在此阶段抛异常, fail-fast, 不会建单、不会进入 doPay
    @Override
    public void doBeforePay(PayStrategyContext context) {
        NormalPayParam payParam = context.getPayParam();
        LeshuaSdkCredential credential = leshuaIsvConfigAssembler.buildConfig(
                payParam.getMchNo(), payParam.getChannelMchNo(), payParam.getCapability());
        context.setChannelConfig(credential);
        // 微信 JSAPI/小程序: 严格解析微信应用并回填 channelAppId, 未绑定在建单前失败(与其余聚合通道同口径)
        leshuaPayService.resolveWxAppIfRequired(payParam);
    }

    @Override
    public PayTradeResultBo doPay(PayStrategyContext context) {
        LeshuaSdkCredential credential = context.getChannelConfig(LeshuaSdkCredential.class);
        return leshuaPayService.pay(context.getTrade(), context.getPayParam(), credential);
    }
}
