package cn.daxpay.open.channel.hmpay.service.payment;

import cn.daxpay.open.channel.hmpay.client.HmpayChannelClient;
import cn.daxpay.open.channel.hmpay.client.credential.HmpaySdkCredential;
import cn.daxpay.open.channel.hmpay.client.req.HmpayRefundReq;
import cn.daxpay.open.channel.hmpay.client.resp.HmpayRefundResp;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 河马付服务商退款执行业务服务
///
/// 通过 [HmpayChannelClient] 调用子应用完成河马付(杉德)退款。
@Slf4j
@Service
@RequiredArgsConstructor
public class HmpayRefundService {

    private final PayTradeManager payTradeManager;
    private final HmpayChannelClient hmpayChannelClient;

    /// 执行退款
    public RefundResultBo refund(RefundOrder refundOrder, HmpaySdkCredential credential) {
        HmpayRefundReq req = buildRequest(refundOrder, credential);

        DaxResult<HmpayRefundResp> result = hmpayChannelClient.refund(req);
        // 子应用返回"结果未知"(上游通道连接中断/读超时): 保持 PROGRESS 交由退款同步查单纠正,
        // 避免误判 FAIL 导致资金悬挂
        if (result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.hmpay.refundFailed", result.getMsg());
        }

        HmpayRefundResp resp = result.getData();
        boolean complete = Boolean.TRUE.equals(resp.getComplete());
        RefundResultBo bo = new RefundResultBo()
                .setOutRefundNo(resp.getTradeNo())
                .setFinishTime(resp.getFinishTime())
                .setComplete(complete);
        // 退款状态: 同步成功(refund_success_time 非空) 视为 SUCCESS, 否则处理中
        bo.setStatus(complete ? RefundOrderStatusEnum.SUCCESS : RefundOrderStatusEnum.PROGRESS);
        return bo;
    }

    HmpayRefundReq buildRequest(RefundOrder refundOrder, HmpaySdkCredential credential) {
        var original = payTradeManager.findByTradeNoAndMch(refundOrder.getTradeNo(), refundOrder.getMchNo())
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.originOrderNotExist"));
        HmpayRefundReq req = new HmpayRefundReq();
        req.setCredential(credential);
        req.setOutRefundNo(refundOrder.getRelationOrderNo());
        // 原商户订单号(支付时下送给杉德的 out_order_no, 即平台支付交易号)
        req.setOutTradeNo(refundOrder.getTradeNo());
        // 原支付下单时间(杉德 order_create_time)，与支付查询使用同一东八区时间。
        req.setOrderCreateTime(HmpayRequestDate.format(original.getCreateTime()));
        req.setAmount(refundOrder.getAmount());
        req.setReason(refundOrder.getReason());
        return req;
    }
}
