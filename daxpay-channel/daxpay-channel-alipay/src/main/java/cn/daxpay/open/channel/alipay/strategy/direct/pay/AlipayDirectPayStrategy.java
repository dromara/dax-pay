package cn.daxpay.open.channel.alipay.strategy.direct.pay;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.service.direct.AlipayDirectConfigAssembler;
import cn.daxpay.open.channel.alipay.service.payment.pay.AlipayPayService;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.strategy.pay.AbsNormalPayStrategy;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 支付宝直连支付策略
///
/// 支付宝直连模式(ProductEnum.ALIPAY)下发起支付的具体执行策略。
/// 配置组装在 [#doBeforePay] 阶段完成(委托 [AlipayDirectConfigAssembler]), 支付执行委托给 [AlipayPayService]。
///
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayDirectPayStrategy extends AbsNormalPayStrategy {

    private final AlipayPayService alipayPayService;
    private final AlipayDirectConfigAssembler alipayDirectConfigAssembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.ALIPAY;
    }

    /// 支付前预处理: 从容器读取通道路由参数, 组装直连通道凭证写入上下文
    /// 配置缺失在此阶段抛异常, fail-fast, 不会进入 doPay
    @Override
    public void doBeforePay(PayStrategyContext context) {
        // 组装直连通道凭证(只依赖请求参数, 订单尚未创建)
        NormalPayParam payParam = context.getPayParam();
        boolean jsapi = PayMethodEnum.ALIPAY_JSAPI.getCode().equals(
                StrUtil.blankToDefault(payParam.getMethod(), payParam.getCapability()));
        // 续付按实际买家应用恢复 op_app_id，保持原请求快照不变。签名仍使用原单 channelAppId。
        if (jsapi && StrUtil.isNotBlank(context.getSubAppId()) && StrUtil.isNotBlank(context.getChannelAppId())) {
            payParam.setChannelAppId(context.getSubAppId());
        }
        AlipaySdkCredential credential = alipayDirectConfigAssembler.buildNewPayConfig(
                payParam, context.getChannelAppId());
        if (jsapi) {
            context.setSubAppId(credential.getMiniAppId());
        }
        context.setChannelConfig(credential);
        // 回填实际使用的通道应用 AppId, 供建单落库为订单快照(关退同步分复用, 对齐微信范式)
        payParam.setChannelAppId(credential.getAliAppId());
    }

    @Override
    public PayTradeResultBo doPay(PayStrategyContext context) {
        // 直接使用 doBeforePay 预组装的通道凭证
        AlipaySdkCredential credential = context.getChannelConfig(AlipaySdkCredential.class);
        return alipayPayService.pay(context.getTrade(), context.getPayParam(), credential);
    }
}
