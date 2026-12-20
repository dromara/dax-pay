package cn.daxpay.open.channel.vbill.service.payment;

import cn.daxpay.open.channel.vbill.client.VbillChannelClient;
import cn.daxpay.open.channel.vbill.client.credential.VbillSdkCredential;
import cn.daxpay.open.channel.vbill.client.req.VbillRefundReq;
import cn.daxpay.open.channel.vbill.client.resp.VbillRefundResp;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 随行付服务商退款执行业务服务
///
/// 通过 [VbillChannelClient] 调用子应用完成随行付退款(`/order/refund`)。
@Slf4j
@Service
@RequiredArgsConstructor
public class VbillRefundService {

    private static final int RESPONSE_VERIFY_FAILED = 10008;

    private final VbillChannelClient vbillChannelClient;

    /// 执行退款
    public RefundResultBo refund(RefundOrder refundOrder, VbillSdkCredential credential) {
        VbillRefundReq req = new VbillRefundReq();
        req.setCredential(credential);
        // 退款单号(作为随行付 ordNo)
        req.setOutRefundNo(refundOrder.getRelationOrderNo());
        // 原支付订单的网关订单号(随行付 uuid)
        req.setOutOrderNo(refundOrder.getOutOrderNo());
        req.setAmount(refundOrder.getAmount());
        req.setReason(refundOrder.getReason());

        DaxResult<VbillRefundResp> result = DaxResult.readChannelSubmission(() -> vbillChannelClient.refund(req));
        // 旧版 Two 将随行付响应验签失败返回 10008，升级过渡期内仍须保留预占。
        if (result.getCode() == RESPONSE_VERIFY_FAILED) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.vbill.refundFailed", result.getMsg());
        }

        VbillRefundResp resp = result.getData();
        // 按随行付原始退款状态判断是否完结，缺失或未知时交退款同步确认。
        RefundOrderStatusEnum status = VbillRefundSyncService.mapRefundStatus(resp.getRefundStatus());
        return new RefundResultBo()
                .setOutRefundNo(resp.getOutRefundOrderNo())
                .setFinishTime(resp.getFinishTime())
                .setStatus(status)
                .setComplete(status != RefundOrderStatusEnum.PROGRESS);
    }
}
