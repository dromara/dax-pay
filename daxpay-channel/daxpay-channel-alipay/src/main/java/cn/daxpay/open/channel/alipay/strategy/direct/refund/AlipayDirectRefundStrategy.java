package cn.daxpay.open.channel.alipay.strategy.direct.refund;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.service.direct.AlipayDirectConfigAssembler;
import cn.daxpay.open.channel.alipay.service.payment.refund.AlipayRefundService;
import cn.daxpay.open.payment.strategy.refund.AbsRefundStrategy;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 支付宝直连退款策略
///
/// 支付宝直连模式(ProductEnum.ALIPAY)下的退款策略。
/// 从退款订单读取通道路由参数(channelMchNo / capability),
/// 组装通道凭证(委托 [AlipayDirectConfigAssembler]), 退款执行委托给 [AlipayRefundService]。
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayDirectRefundStrategy extends AbsRefundStrategy {

    private final AlipayRefundService alipayRefundService;
    private final AlipayDirectConfigAssembler alipayDirectConfigAssembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.ALIPAY;
    }

    @Override
    public RefundResultBo doRefund(RefundOrder refundOrder) {
        // 组装直连通道调用凭证(channelAppId 为退款单快照, 继承原支付单, 保证退款与下单同一应用)
        AlipaySdkCredential credential = alipayDirectConfigAssembler.buildReplayConfig(
                refundOrder.getMchNo(), refundOrder.getChannelMchNo(), refundOrder.getCapability(),
                refundOrder.getChannelAppId(), refundOrder.isLegacyAppSnapshot());
        return alipayRefundService.refund(refundOrder, credential);
    }
}
