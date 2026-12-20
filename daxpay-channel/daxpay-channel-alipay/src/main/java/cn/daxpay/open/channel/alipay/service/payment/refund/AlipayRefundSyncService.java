package cn.daxpay.open.channel.alipay.service.payment.refund;

import cn.daxpay.open.channel.alipay.client.AlipayChannelClient;
import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.client.req.AlipayRefundSyncReq;
import cn.daxpay.open.channel.alipay.client.resp.AlipayRefundSyncResp;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 支付宝退款同步业务服务
///
/// 通过 [AlipayChannelClient] 调用子应用 dax-pay-channel-one 查询支付宝退款状态,
/// 将支付宝 refund_status 映射为平台 [RefundOrderStatusEnum]。
///
/// 映射规则:
/// - REFUND_SUCCESS → SUCCESS(退款成功)
/// - 其他 → PROGRESS(退款中)
/// - 查询失败 → syncSuccess=false
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayRefundSyncService {

    private final AlipayChannelClient alipayChannelClient;

    /// 退款成功状态码
    private static final String REFUND_SUCCESS = "REFUND_SUCCESS";

    /// 执行支付宝退款同步查询
    ///
    /// @param refundOrder 退款订单(refundNo 作为 out_request_no, orderNo 作为 out_trade_no)
    /// @param credential  通道调用凭证
    /// @return 同步结果(含映射后的退款状态)
    public RefundResultBo sync(RefundOrder refundOrder, AlipaySdkCredential credential) {
        // 构建请求
        var req = new AlipayRefundSyncReq();
        req.setOutTradeNo(refundOrder.getTradeNo());
        req.setTradeNo(refundOrder.getOutOrderNo());
        req.setOutRequestNo(refundOrder.getRelationOrderNo());
        req.setCredential(credential);

        // 调用子应用
        DaxResult<AlipayRefundSyncResp> result = alipayChannelClient.refundSync(req);
        if (result == null) {
            return new RefundResultBo().setSyncSuccess(false);
        }
        if (result.getCode() != 0) {
            log.error("支付宝通道退款同步失败: refundNo={}, msg={}", refundOrder.getRefundNo(), result.getMsg());
            RefundResultBo bo = new RefundResultBo();
            bo.setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
            return bo;
        }

        return toSyncResult(refundOrder, result.getData());
    }

    /// 解析子应用响应, 映射 refund_status → [RefundOrderStatusEnum]
    static RefundResultBo toSyncResult(RefundOrder order, AlipayRefundSyncResp resp) {
        RefundResultBo bo = new RefundResultBo();
        // 首次补查时通道退款号可能尚未落库。同一支付可多次部分退款，必须先匹配原退款请求号和支付单。
        if (resp == null || StrUtil.isNotBlank(resp.getSubCode())
                || (StrUtil.isNotBlank(resp.getCode()) && !"10000".equals(resp.getCode()))
                || StrUtil.isBlank(resp.getOutRequestNo()) || !resp.getOutRequestNo().equals(order.getRelationOrderNo())
                || StrUtil.isBlank(resp.getOutTradeNo()) || !resp.getOutTradeNo().equals(order.getTradeNo())
                || (StrUtil.isNotBlank(order.getOutOrderNo()) && !order.getOutOrderNo().equals(resp.getTradeNo()))) {
            log.warn("支付宝退款查询结果缺失、异常或与原单不符, refundNo={}", order.getRefundNo());
            return bo.setSyncSuccess(false);
        }
        bo.setOutRefundNo(resp.getOutRequestNo());

        // REFUND_SUCCESS → 退款成功
        if (REFUND_SUCCESS.equals(resp.getRefundStatus())) {
            return bo.setComplete(true)
                    .setStatus(RefundOrderStatusEnum.SUCCESS)
                    .setFinishTime(resp.getFinishTime())
                    .setRefundAmount(resp.getRefundAmount());
        }

        // 未查询到或处理中
        return bo.setComplete(false)
                .setStatus(RefundOrderStatusEnum.PROGRESS);
    }
}
