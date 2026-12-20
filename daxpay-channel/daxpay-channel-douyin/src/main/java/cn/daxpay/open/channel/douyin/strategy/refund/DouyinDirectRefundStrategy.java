package cn.daxpay.open.channel.douyin.strategy.refund;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.service.direct.DouyinDirectConfigAssembler;
import cn.daxpay.open.channel.douyin.service.payment.refund.DouyinRefundService;
import cn.daxpay.open.payment.strategy.refund.AbsRefundStrategy;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 抖音直连退款策略
///
/// 抖音直连模式(ProductEnum.DOUYIN_PAY)下的退款策略。
/// 组装通道凭证(委托 [DouyinDirectConfigAssembler]), 退款执行委托给 [DouyinRefundService]。
@Slf4j
@Service
@RequiredArgsConstructor
public class DouyinDirectRefundStrategy extends AbsRefundStrategy {

    private final DouyinRefundService douyinRefundService;
    private final DouyinDirectConfigAssembler douyinDirectConfigAssembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.DOUYIN_PAY;
    }

    @Override
    public RefundResultBo doRefund(RefundOrder refundOrder) {
        if (StrUtil.isBlank(refundOrder.getChannelAppId())) {
            // 抖音退款必须上送原支付应用，禁止按当前绑定重新选择。
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.payment.douyin.appNotFound");
        }
        // channelAppId 为退款单快照(继承原支付单, 保证退款与下单同一应用)
        DouyinSdkCredential credential = douyinDirectConfigAssembler.buildConfig(
                refundOrder.getMchNo(), refundOrder.getChannelMchNo(), refundOrder.getCapability(),
                refundOrder.getChannelAppId());
        return douyinRefundService.refund(refundOrder, credential);
    }
}
