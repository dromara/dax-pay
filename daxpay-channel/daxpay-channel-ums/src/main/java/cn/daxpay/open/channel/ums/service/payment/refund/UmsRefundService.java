package cn.daxpay.open.channel.ums.service.payment.refund;

import cn.daxpay.open.channel.ums.client.UmsChannelClient;
import cn.daxpay.open.channel.ums.client.credential.UmsSdkCredential;
import cn.daxpay.open.channel.ums.client.enums.UmsPayMethod;
import cn.daxpay.open.channel.ums.client.req.UmsRefundReq;
import cn.daxpay.open.channel.ums.client.resp.UmsRefundResp;
import cn.daxpay.open.channel.ums.code.UmsCode;
import cn.daxpay.open.channel.ums.util.UmsDateUtil;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 银联商务退款业务服务
///
/// 通过 [UmsChannelClient] 调用子应用发起银联商务退款。
/// 支付方式(method)由产品执行策略按所属产品决定: 扫码类走 bills 退款, H5 类走 netpay 退款。
@Slf4j
@Service
@RequiredArgsConstructor
public class UmsRefundService {

    private final UmsChannelClient umsChannelClient;
    private final PlatformUrlConfigService platformUrlConfigService;
    private final PayTradeManager payTradeManager;

    /// 执行银联商务退款
    public RefundResultBo refund(RefundOrder refundOrder, UmsSdkCredential credential, UmsPayMethod method) {
        UmsRefundReq req = new UmsRefundReq();
        req.setOutTradeNo(refundOrder.getTradeNo());
        req.setOutRefundNo(refundOrder.getRelationOrderNo());
        req.setRefundAmount(refundOrder.getAmount());
        req.setReason(refundOrder.getReason());
        if (method != UmsPayMethod.BARCODE) {
            req.setNotifyUrl(this.buildRefundNotifyUrl(refundOrder));
        }
        // 支付方式由产品策略决定(扫码类走 bills 退款, H5 类走 netpay 退款)
        req.setMethod(method);
        req.setCredential(credential);

        // 银联商务扫码退款需要 billDate(原订单创建日, 子应用按通道时区转换)
        payTradeManager.findByTradeNo(refundOrder.getTradeNo())
                .ifPresentOrElse(
                        t -> req.setBillDate(t.getCreateTime()),
                        () -> log.warn("银联商务退款未查到原交易({}), billDate 未填充, 银商可能拒绝",
                                refundOrder.getTradeNo()));

        DaxResult<UmsRefundResp> result = umsChannelClient.refund(req);
        // 子应用返回"结果未知": 请求可能已送达通道, 保持 PROGRESS,
        // 交由退款同步查单纠正, 避免误判失败导致资金悬挂
        if (result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            log.error("银联商务通道退款失败: refundNo={}, msg={}", refundOrder.getRefundNo(), result.getMsg());
            return new RefundResultBo()
                    .setComplete(false)
                    .setStatus(RefundOrderStatusEnum.FAIL)
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }

        return toRefundResult(result.getData());
    }

    /// 生成银联商务退款异步通知地址
    private String buildRefundNotifyUrl(RefundOrder refundOrder) {
        String base = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (StrUtil.isBlank(base)) {
            throw new IllegalStateException("平台后端访问地址(backendBaseUrl)未配置, 无法生成银联商务退款回调地址");
        }
        return StrUtil.format("{}/unipay/callback/{}/{}/ums/refund",
                base, refundOrder.getMchNo(), refundOrder.getChannelMchNo());
    }

    /// 解析子应用响应
    private RefundResultBo toRefundResult(UmsRefundResp resp) {
        RefundResultBo bo = new RefundResultBo();
        bo.setOutRefundNo(resp.getOutRefundNo());
        // 退款完成时间(银联商务返回东八区本地时间, 由 UmsDateUtil 解析为带偏移的 OffsetDateTime)
        bo.setFinishTime(UmsDateUtil.parseCst(resp.getFinishTime()));
        // SUCCESS 退款即时成功; 其他状态需同步查询确认
        if (UmsCode.REFUND_STATUS_SUCCESS.equals(resp.getRefundStatus())) {
            bo.setComplete(true)
                    .setStatus(RefundOrderStatusEnum.SUCCESS);
        } else {
            bo.setComplete(false)
                    .setStatus(RefundOrderStatusEnum.PROGRESS);
        }
        return bo;
    }
}
