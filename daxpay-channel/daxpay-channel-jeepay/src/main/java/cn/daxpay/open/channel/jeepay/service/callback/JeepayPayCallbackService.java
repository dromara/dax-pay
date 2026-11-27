package cn.daxpay.open.channel.jeepay.service.callback;

import cn.daxpay.open.channel.jeepay.client.JeepayChannelClient;
import cn.daxpay.open.channel.jeepay.client.credential.JeepaySdkCredential;
import cn.daxpay.open.channel.jeepay.client.req.JeepayCallbackParseReq;
import cn.daxpay.open.channel.jeepay.client.resp.JeepayCallbackParseResp;
import cn.daxpay.open.channel.jeepay.dao.JeepayKeyConfigManager;
import cn.daxpay.open.channel.jeepay.entity.JeepayKeyConfig;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # Jeepay支付回调处理服务
///
/// Jeepay 异步通知(form 参数形态) → 主应用收集请求参数 → 携凭证转发子应用验签与解析
/// (MD5 + 应用密钥) → 构建 [CallbackData] 交由 [PayCallbackService] 更新订单状态。
///
/// 凭 mchOrderNo 反查 PayTrade; 主应用零加密代码, 验签/解析集中在子应用 dax-pay-channel-two。
/// Jeepay 退款通知不接入(退款查询兜底), 本服务仅处理支付回调。
///
/// 异步通知应答: 处理成功返回纯文本 `success`(不区分大小写且前后不能有空格换行), 其他视为失败重试。
@Slf4j
@Service
@RequiredArgsConstructor
public class JeepayPayCallbackService {

    private static final String NOTIFY_SUCCESS = "success";

    private static final String NOTIFY_FAIL = "fail";

    private final JeepayChannelClient jeepayChannelClient;

    private final JeepayKeyConfigManager jeepayKeyConfigManager;

    private final PayCallbackService payCallbackService;

    private final PayCallbackRecordService payCallbackRecordService;

    /// 支付回调处理
    public String payHandle(String channelMchNo, HttpServletRequest request) {
        // 1. 收集回调参数(Jeepay 通知为 form 参数形态, 含 sign 字段)
        Map<String, String> params = collectParams(request);
        Map<String, Object> notify = new HashMap<>();
        notify.put("params", params);

        // 2. 解析验签凭证(通道商户维度密钥, 只读查询)
        JeepayKeyConfig keyConfig = jeepayKeyConfigManager.findByChannelMchNo(channelMchNo)
                .orElse(null);
        if (Objects.isNull(keyConfig) || Objects.isNull(keyConfig.getAppSecret())) {
            log.error("Jeepay支付回调: 通道密钥未配置, 无法验签, channelMchNo={}", channelMchNo);
            CallbackData failData = new CallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("Jeepay支付回调: 通道密钥未配置");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return NOTIFY_FAIL;
        }

        // 3. 转发子应用验签解析
        JeepayCallbackParseResp resp = parse(params, keyConfig);
        if (Objects.isNull(resp) || !Boolean.TRUE.equals(resp.getSuccess())) {
            log.error("Jeepay支付回调验签失败: channelMchNo={}", channelMchNo);
            CallbackData failData = new CallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("Jeepay支付回调验签失败");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return NOTIFY_FAIL;
        }

        // 4. 构建 CallbackData 交框架更新订单状态
        CallbackData callbackData = new CallbackData();
        callbackData.setTradeNo(resp.getOutTradeNo());
        callbackData.setOutTradeNo(resp.getTradeNo());
        callbackData.setAmount(resp.getAmount());
        if (Objects.equals(resp.getTradeStatus(), "SUCCESS")) {
            callbackData.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        } else {
            callbackData.setCallbackErrorMsg("Jeepay回调状态非成功: " + resp.getTradeStatus());
        }
        callbackData.setFinishTime(resp.getFinishTime());
        notify.put("outTradeNo", resp.getOutTradeNo());
        notify.put("tradeNo", resp.getTradeNo());
        notify.put("channelOrderNo", resp.getChannelOrderNo());
        notify.put("amount", resp.getAmount());
        notify.put("tradeStatus", resp.getTradeStatus());
        callbackData.setCallbackData(notify);
        try {
            payCallbackService.payCallback(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让Jeepay重发(应答成功会让本次回调被丢弃)
            log.warn("Jeepay支付回调正在处理中, 应答失败等待Jeepay重发: tradeNo={}", callbackData.getTradeNo());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return NOTIFY_FAIL;
        } catch (Exception e) {
            log.error("Jeepay支付回调业务处理失败: tradeNo={}", callbackData.getTradeNo(), e);
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return NOTIFY_FAIL;
        }
        payCallbackRecordService.savePay(channelMchNo, callbackData);
        return NOTIFY_SUCCESS;
    }

    /// 收集回调请求参数(form 参数/query 均兼容, 键值转为字符串形态)
    private Map<String, String> collectParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values != null && values.length > 0) {
                params.put(key, values[0]);
            }
        });
        return params;
    }

    /// 组装凭证并转发子应用验签解析
    private JeepayCallbackParseResp parse(Map<String, String> params, JeepayKeyConfig keyConfig) {
        JeepaySdkCredential credential = new JeepaySdkCredential();
        credential.setServerUrl(keyConfig.getServerUrl());
        credential.setMchNo(keyConfig.getJeepayMchNo());
        credential.setAppId(keyConfig.getAppId());
        credential.setAppSecret(keyConfig.getAppSecret());
        JeepayCallbackParseReq req = new JeepayCallbackParseReq();
        req.setCredential(credential);
        req.setParams(params);
        var result = jeepayChannelClient.parsePayCallback(req);
        if (result.getCode() != 0) {
            log.error("Jeepay回调: 子应用解析失败: {}", result.getMsg());
            return null;
        }
        return result.getData();
    }
}
