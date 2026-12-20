package cn.daxpay.open.channel.dougong.service.payment;

import cn.daxpay.open.channel.dougong.client.DougongChannelClient;
import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;
import cn.daxpay.open.channel.dougong.client.req.DougongRefundReq;
import cn.daxpay.open.channel.dougong.client.resp.DougongRefundResp;
import cn.daxpay.open.payment.trade.enums.RefundOrderStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.RefundResultBo;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 斗拱服务商退款执行业务服务
///
/// 通过 [DougongChannelClient] 调用子应用完成斗拱(汇付)退款。
@Slf4j
@Service
@RequiredArgsConstructor
public class DougongRefundService {

    private final PayTradeManager payTradeManager;
    private final DougongChannelClient dougongChannelClient;
    private final PlatformUrlConfigService platformUrlConfigService;

    /// 执行退款
    public RefundResultBo refund(RefundOrder refundOrder, DougongSdkCredential credential) {
        DougongRefundReq req = buildRequest(refundOrder, credential);
        req.setNotifyUrl(this.buildRefundNotifyUrl(refundOrder));

        DaxResult<DougongRefundResp> result = dougongChannelClient.refund(req);
        // 子应用返回"结果未知"(上游通道连接中断/读超时): 保持 PROGRESS 交由退款同步查单纠正,
        // 避免误判 FAIL 导致资金悬挂
        if (result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            // 子应用返回失败时打出原始错误(汇付侧真实原因), 异常参数只透传给前端不进 ERROR 日志
            log.error("斗拱退款子应用调用失败: refundNo={}, code={}, msg={}",
                    refundOrder.getRefundNo(), result.getCode(), result.getMsg());
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.dougong.refundFailed", result.getMsg());
        }

        DougongRefundResp resp = result.getData();
        boolean complete = Boolean.TRUE.equals(resp.getComplete());
        RefundResultBo bo = new RefundResultBo()
                .setOutRefundNo(resp.getTradeNo())
                .setFinishTime(resp.getFinishTime())
                .setComplete(complete);
        // 退款状态: 同步成功(S) 视为 SUCCESS, 否则处理中(待异步通知或同步确认)
        bo.setStatus(complete ? RefundOrderStatusEnum.SUCCESS : RefundOrderStatusEnum.PROGRESS);
        return bo;
    }

    /// 生成斗拱退款异步通知地址(汇付→平台)
    ///
    /// 路径约定: `{backendBaseUrl}/unipay/callback/{mchNo}/{channelMchNo}/dougong/refund`
    private String buildRefundNotifyUrl(RefundOrder refundOrder) {
        String base = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (StrUtil.isBlank(base)) {
            return null;
        }
        return StrUtil.format("{}/unipay/callback/{}/{}/dougong/refund",
                base, refundOrder.getMchNo(), refundOrder.getChannelMchNo());
    }

    DougongRefundReq buildRequest(RefundOrder refundOrder, DougongSdkCredential credential) {
        var original = payTradeManager.findByTradeNoAndMch(refundOrder.getTradeNo(), refundOrder.getMchNo())
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.originOrderNotExist"));
        DougongRefundReq req = new DougongRefundReq();
        req.setCredential(credential);
        // 退款单号(作为汇付 reqSeqId)
        req.setOutRefundNo(refundOrder.getRelationOrderNo());
        // 原汇付支付流水号(原支付 hf_seq_id)
        req.setTradeNo(refundOrder.getOutOrderNo());
        // 原请求日期取支付日期，退款请求日期取退款建单日期，跨日退查仍使用同一组请求标识。
        req.setOrgReqDate(DougongRequestDate.format(original.getCreateTime()));
        req.setReqDate(DougongRequestDate.format(refundOrder.getCreateTime()));
        req.setAmount(refundOrder.getAmount());
        req.setReason(refundOrder.getReason());
        return req;
    }
}
