package cn.daxpay.open.channel.dougong.service.payment;

import cn.daxpay.open.channel.dougong.client.DougongChannelClient;
import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;
import cn.daxpay.open.channel.dougong.client.req.DougongRefundSyncReq;
import cn.daxpay.open.channel.dougong.client.resp.DougongRefundSyncResp;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 斗拱服务商退款同步业务服务
///
/// 通过 [DougongChannelClient] 调用子应用查询斗拱(汇付)退款状态。
@Slf4j
@Service
@RequiredArgsConstructor
public class DougongRefundSyncService {

    private final DougongChannelClient dougongChannelClient;

    /// 查询退款状态
    public RefundResultBo sync(RefundOrder refundOrder, DougongSdkCredential credential) {
        DougongRefundSyncReq req = new DougongRefundSyncReq();
        req.setCredential(credential);
        // 原汇付退款流水号
        req.setTradeNo(refundOrder.getOutRefundNo());
        req.setOrgReqSeqId(refundOrder.getRelationOrderNo());
        req.setOrgReqDate(DougongRequestDate.format(refundOrder.getCreateTime()));

        DaxResult<DougongRefundSyncResp> result = dougongChannelClient.refundSync(req);
        RefundResultBo bo = new RefundResultBo();
        if (result.getCode() != 0) {
            // 退款同步失败保持处理中(不抛异常), 打出子应用原始错误便于排查
            log.warn("斗拱退款同步子应用调用失败: refundNo={}, code={}, msg={}",
                    refundOrder.getRefundNo(), result.getCode(), result.getMsg());
            bo.setComplete(false);
            bo.setStatus(RefundOrderStatusEnum.PROGRESS);
            return bo;
        }

        DougongRefundSyncResp resp = result.getData();
        bo.setRefundAmount(resp.getAmount());
        bo.setOutRefundNo(resp.getTradeNo())
                .setFinishTime(resp.getFinishTime());
        // 退款状态: S→SUCCESS, F→FAIL, 其他→PROGRESS
        if (Objects.equals(resp.getRefundState(), "S")) {
            bo.setStatus(RefundOrderStatusEnum.SUCCESS).setComplete(true);
        } else if (Objects.equals(resp.getRefundState(), "F")) {
            bo.setStatus(RefundOrderStatusEnum.FAIL).setComplete(true);
        } else {
            bo.setStatus(RefundOrderStatusEnum.PROGRESS).setComplete(false);
        }
        return bo;
    }
}
