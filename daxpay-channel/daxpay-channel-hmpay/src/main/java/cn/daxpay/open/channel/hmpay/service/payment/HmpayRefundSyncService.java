package cn.daxpay.open.channel.hmpay.service.payment;

import cn.daxpay.open.channel.hmpay.client.HmpayChannelClient;
import cn.daxpay.open.channel.hmpay.client.credential.HmpaySdkCredential;
import cn.daxpay.open.channel.hmpay.client.req.HmpayRefundSyncReq;
import cn.daxpay.open.channel.hmpay.client.resp.HmpayRefundSyncResp;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 河马付服务商退款同步业务服务
///
/// 通过 [HmpayChannelClient] 调用子应用查询河马付(杉德)退款状态。
@Slf4j
@Service
@RequiredArgsConstructor
public class HmpayRefundSyncService {

    private final HmpayChannelClient hmpayChannelClient;

    /// 查询退款状态
    public RefundResultBo sync(RefundOrder refundOrder, HmpaySdkCredential credential) {
        HmpayRefundSyncReq req = new HmpayRefundSyncReq();
        req.setCredential(credential);
        req.setOutTradeNo(refundOrder.getTradeNo());
        req.setOutRefundNo(refundOrder.getRelationOrderNo());

        DaxResult<HmpayRefundSyncResp> result = hmpayChannelClient.refundSync(req);
        RefundResultBo bo = new RefundResultBo();
        if (result.getCode() != 0) {
            bo.setComplete(false);
            bo.setStatus(RefundOrderStatusEnum.PROGRESS);
            return bo;
        }

        HmpayRefundSyncResp resp = result.getData();
        bo.setRefundAmount(resp.getAmount());
        bo.setOutRefundNo(resp.getTradeNo())
                .setFinishTime(resp.getFinishTime());
        // 退款状态: SUCCESS→SUCCESS, FAIL→FAIL, 其他→PROGRESS
        if (Objects.equals(resp.getRefundState(), "SUCCESS")) {
            bo.setStatus(RefundOrderStatusEnum.SUCCESS).setComplete(true);
        } else if (Objects.equals(resp.getRefundState(), "FAIL")) {
            bo.setStatus(RefundOrderStatusEnum.FAIL).setComplete(true);
        } else {
            bo.setStatus(RefundOrderStatusEnum.PROGRESS).setComplete(false);
        }
        return bo;
    }
}
