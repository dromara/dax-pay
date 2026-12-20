package cn.daxpay.open.channel.fuyou.service.payment;

import cn.daxpay.open.channel.fuyou.client.FuyouChannelClient;
import cn.daxpay.open.channel.fuyou.client.credential.FuyouSdkCredential;
import cn.daxpay.open.channel.fuyou.client.req.FuyouCloseReq;
import cn.daxpay.open.channel.fuyou.client.resp.FuyouCloseResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.PayTradeContainerFields;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 富友服务商关闭订单业务服务
///
/// 富友仅提供关单接口(`/closeorder`), 无撤销接口, `useCancel` 参数被忽略, 统一走关单。
/// 关单仅对主扫(扫码)未完成订单有效。
@Slf4j
@Service
@RequiredArgsConstructor
public class FuyouCloseService {

    private final FuyouChannelClient fuyouChannelClient;
    private final PayTradeContainerFields payTradeContainerFields;

    /// 关闭订单(富友无撤销, 统一关单)
    public CloseTypeEnum close(PayTrade order, FuyouSdkCredential credential, boolean useCancel) {
        FuyouCloseReq req = new FuyouCloseReq();
        req.setCredential(credential);
        var fields = payTradeContainerFields.resolve(order);
        req.setRelationOrderNo(fields.relationOrderNo());
        req.setTradeProduct(fields.tradeProduct());
        return verifyCloseResult(order.getTradeNo(), req.getRelationOrderNo(), fuyouChannelClient.close(req));
    }

    static CloseTypeEnum verifyCloseResult(String tradeNo, String relationOrderNo, DaxResult<FuyouCloseResp> result) {
        if (result == null || result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        }
        if (result.getCode() != 0) {
            log.warn("富友关单失败: tradeNo={}, code={}, msg={}", tradeNo, result.getCode(), result.getMsg());
            throw new BizInfoException(DaxPayErrorCode.OPERATION_FAIL, "pay.error.pay.closeFailed");
        }
        var response = result.getData();
        if (response == null || StrUtil.isBlank(relationOrderNo)
                || !relationOrderNo.equals(response.getOutTradeNo())) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        }
        return CloseTypeEnum.CLOSE;
    }
}
