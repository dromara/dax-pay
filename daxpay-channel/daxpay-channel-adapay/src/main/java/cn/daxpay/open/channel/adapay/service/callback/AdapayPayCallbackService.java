package cn.daxpay.open.channel.adapay.service.callback;

import cn.daxpay.open.channel.adapay.client.AdapayChannelClient;
import cn.daxpay.open.channel.adapay.client.credential.AdapaySdkCredential;
import cn.daxpay.open.channel.adapay.client.req.AdapayCallbackParseReq;
import cn.daxpay.open.channel.adapay.client.resp.AdapayCallbackParseResp;
import cn.daxpay.open.channel.adapay.code.AdapayCode;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # Adapay 支付回调处理服务
///
/// Adapay 异步通知 → 主应用接收原始 body → 转发子应用验签与解析(平台公钥 SHA1withRSA) →
/// 构建 [CallbackData] 交由 [PayCallbackService] 更新订单状态。
///
/// 验签只需全局平台公钥(子应用内置默认), 不需 channelMchNo, 凭 order_no 反查 PayTrade。
/// 主应用零加密代码, 验签/解析集中在子应用 dax-pay-channel-two。
@Slf4j
@Service
@RequiredArgsConstructor
public class AdapayPayCallbackService {

    private final AdapayChannelClient adapayChannelClient;
    private final PayCallbackService payCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 支付回调处理
    public String payHandle(String channelMchNo, HttpServletRequest request) {
        // 1. 提取回调表单参数(Adapay 异步通知为 application/x-www-form-urlencoded, 含 data + sign)
        String data = request.getParameter("data");
        String sign = request.getParameter("sign");
        Map<String, Object> notify = new HashMap<>();
        notify.put("data", data);
        notify.put("sign", sign);
        if (StrUtil.isBlank(data) || StrUtil.isBlank(sign)) {
            log.error("Adapay 支付回调: data 或 sign 为空");
            CallbackData failData = new CallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("Adapay 支付回调: data 或 sign 为空");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return AdapayCode.NOTIFY_FAIL;
        }

        // 2. 转发子应用验签解析(publicKey 为空, 子应用用全局默认平台公钥)
        AdapayCallbackParseResp resp = parse(data, sign, false);
        if (Objects.isNull(resp) || !Boolean.TRUE.equals(resp.getSuccess())) {
            log.error("Adapay 支付回调验签失败");
            CallbackData failData = new CallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("Adapay 支付回调验签失败");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return AdapayCode.NOTIFY_FAIL;
        }

        // 3. 构建 CallbackData 交框架更新订单状态
        CallbackData callbackData = new CallbackData();
        // order_no = 下单时传入的平台 tradeNo
        callbackData.setTradeNo(resp.getOutTradeNo());
        // id = Adapay 支付对象 ID
        callbackData.setOutTradeNo(resp.getTradeNo());
        if (Objects.equals(resp.getTradeStatus(), "SUCCESS")) {
            callbackData.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        } else {
            callbackData.setCallbackErrorMsg("Adapay 回调状态非成功: " + resp.getTradeStatus());
        }
        callbackData.setFinishTime(resp.getFinishTime());
        notify.put("outTradeNo", resp.getOutTradeNo());
        notify.put("tradeNo", resp.getTradeNo());
        notify.put("tradeStatus", resp.getTradeStatus());
        callbackData.setCallbackData(notify);
        try {
            payCallbackService.payCallback(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让 Adapay 重发(应答成功会让本次回调被丢弃)
            log.warn("Adapay 支付回调正在处理中, 应答失败等待 Adapay 重发: tradeNo={}", callbackData.getTradeNo());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return AdapayCode.NOTIFY_FAIL;
        } catch (Exception e) {
            log.error("Adapay 支付回调业务处理失败: tradeNo={}", callbackData.getTradeNo(), e);
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return AdapayCode.NOTIFY_FAIL;
        }
        payCallbackRecordService.savePay(channelMchNo, callbackData);
        return AdapayCode.NOTIFY_SUCCESS;
    }

    /// 转发子应用验签解析
    private AdapayCallbackParseResp parse(String data, String sign, boolean refund) {
        AdapaySdkCredential credential = new AdapaySdkCredential();
        AdapayCallbackParseReq req = new AdapayCallbackParseReq();
        req.setCredential(credential);
        req.setData(data);
        req.setSign(sign);
        var result = refund
                ? adapayChannelClient.parseRefundCallback(req)
                : adapayChannelClient.parsePayCallback(req);
        if (result.getCode() != 0) {
            log.error("Adapay 回调: 子应用解析失败: {}", result.getMsg());
            return null;
        }
        return result.getData();
    }
}
