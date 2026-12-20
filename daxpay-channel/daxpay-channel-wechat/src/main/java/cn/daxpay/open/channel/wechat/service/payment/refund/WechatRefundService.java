package cn.daxpay.open.channel.wechat.service.payment.refund;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatRefundReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatRefundResp;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 微信退款业务服务
///
/// 通过 [WechatChannelClient] 调用子应用 dax-pay-channel-one 发起微信退款。
/// 请求构建、结果判定在本类中完成。
///
/// 退款状态 status 判定:
/// - SUCCESS / CLOSED → 终态(complete=true), 分别对应退款成功、退款关闭
/// - PROCESSING / ABNORMAL → 未终态(complete=false), 需退款同步查询确认最终状态
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatRefundService {

    private final WechatChannelClient wechatChannelClient;
    private final PlatformUrlConfigService platformUrlConfigService;

    /// 微信退款状态
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_CLOSED = "CLOSED";
    private static final String STATUS_ABNORMAL = "ABNORMAL";

    /// 执行微信退款
    ///
    /// @param refundOrder 退款订单(refundNo 作为 out_refund_no, orderNo 作为 out_trade_no, outOrderNo 作为 transaction_id)
    /// @param credential  通道调用凭证
    /// @return 退款结果(含映射后的退款状态)
    public RefundResultBo refund(RefundOrder refundOrder, WechatSdkCredential credential) {
        // 构建请求
        WechatRefundReq req = new WechatRefundReq();
        req.setOutTradeNo(refundOrder.getTradeNo());
        req.setTransactionId(refundOrder.getOutOrderNo());
        req.setOutRefundNo(refundOrder.getRelationOrderNo());
        // 微信退款需原订单总额(orderAmount)与退款金额(amount)
        req.setTotalAmount(refundOrder.getOrderAmount());
        req.setRefundAmount(refundOrder.getAmount());
        req.setReason(refundOrder.getReason());
        // 通道通知地址: 始终使用平台回调 URL(微信→平台), 禁止用 refundOrder.notifyUrl(商户出站地址)
        req.setNotifyUrl(this.buildRefundNotifyUrl(refundOrder));
        req.setCredential(credential);

        // 调用子应用
        DaxResult<WechatRefundResp> result = wechatChannelClient.refund(req);
        // 子应用返回"结果未知": 请求可能已送达通道, 保持 PROGRESS,
        // 交由退款同步查单纠正, 避免误判失败导致资金悬挂
        if (result == null) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        }
        if (result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            log.error("微信通道退款失败: refundNo={}, msg={}", refundOrder.getRefundNo(), result.getMsg());
            RefundResultBo bo = new RefundResultBo();
            bo.setComplete(false)
                    .setStatus(RefundOrderStatusEnum.FAIL)
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
            return bo;
        }

        var response = result.getData();
        if (response == null || StrUtil.isBlank(response.getStatus())
                || !RefundResultBo.matchesRequestRefs(refundOrder, response.getOutRefundNo(),
                response.getOutTradeNo(), response.getTransactionId())) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        }
        return toRefundResult(response);
    }

    /// 生成微信退款异步通知地址(微信→平台)
    ///
    /// 路径约定: `{backendBaseUrl}/unipay/callback/{mchNo}/{channelMchNo}/wechat/refund`
    private String buildRefundNotifyUrl(RefundOrder refundOrder) {
        String base = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (StrUtil.isBlank(base)) {
            throw new BizInfoException(DaxPayErrorCode.CONFIG_ERROR, "error.common.backendBaseUrlNotConfigured");
        }
        return StrUtil.format("{}/unipay/callback/{}/{}/wechat/refund",
                base, refundOrder.getMchNo(), refundOrder.getChannelMchNo());
    }

    /// 解析子应用响应
    private RefundResultBo toRefundResult(WechatRefundResp resp) {
        RefundResultBo bo = new RefundResultBo();
        // refund_id 是微信退款流水号，out_refund_no 是发起时上送的关联号。
        bo.setOutRefundNo(resp.getRefundId());
        bo.setFinishTime(resp.getFinishTime());
        bo.setRefundAmount(resp.getRefundAmount());
        // SUCCESS / CLOSED 分别表示退款成功和关闭，其余状态需同步查询确认
        if (STATUS_SUCCESS.equals(resp.getStatus())) {
            bo.setComplete(true)
                    .setStatus(RefundOrderStatusEnum.SUCCESS);
        } else if (STATUS_CLOSED.equals(resp.getStatus())) {
            bo.setComplete(true)
                    .setStatus(RefundOrderStatusEnum.CLOSE);
        } else {
            bo.setComplete(false)
                    .setStatus(RefundOrderStatusEnum.PROGRESS);
            if (STATUS_ABNORMAL.equals(resp.getStatus())) {
                bo.setSyncErrorMsg(STATUS_ABNORMAL);
            }
        }
        return bo;
    }
}
