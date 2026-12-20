package cn.daxpay.open.channel.wechat.service.callback;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatCallbackParseReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatCallbackParseResp;
import cn.daxpay.open.channel.wechat.code.WechatCallbackFailMsg;
import cn.daxpay.open.channel.wechat.code.WechatCode;
import cn.daxpay.open.channel.wechat.service.direct.WechatDirectConfigAssembler;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvConfigAssembler;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # 微信支付回调处理服务
///
/// 微信异步通知 → 主应用接收原始 header + body → 按 channelMchNo 组装凭证 →
/// 转发到子应用用 NotificationParser 验签解密 →
/// 构建 [CallbackData] 交由 [PayCallbackService] 更新订单状态。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatPayCallbackService {

    private final WechatChannelClient wechatChannelClient;
    private final WechatDirectConfigAssembler wechatDirectConfigAssembler;
    private final WechatIsvConfigAssembler wechatIsvConfigAssembler;
    private final PayCallbackService payCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 直连支付回调处理
    public String payHandle(String mchNo, String channelMchNo, HttpServletRequest request) {
        return this.doPayHandle(mchNo, channelMchNo, request, false);
    }

    /// 服务商支付回调处理
    public String isvPayHandle(String mchNo, String channelMchNo, HttpServletRequest request) {
        return this.doPayHandle(mchNo, channelMchNo, request, true);
    }

    private String doPayHandle(String mchNo, String channelMchNo, HttpServletRequest request, boolean isv) {
        // 1. 提取回调原始数据
        String body = JakartaServletUtil.getBody(request);
        Map<String, String> headerMap = JakartaServletUtil.getHeaderMap(request);

        // 2. 组装凭证(直连/服务商分发); 回调不解析应用, 只装载密钥与证书并校验通道商户归属
        WechatSdkCredential credential = isv
                ? wechatIsvConfigAssembler.buildCallbackConfig(mchNo, channelMchNo)
                : wechatDirectConfigAssembler.buildCallbackConfig(mchNo, channelMchNo);

        // 3. 转发到子应用验签
        WechatCallbackParseReq req = new WechatCallbackParseReq();
        req.setCredential(credential);
        req.setBody(body);
        req.setSerial(this.getHeader(headerMap, WechatCode.HEADER_SERIAL));
        req.setNonce(this.getHeader(headerMap, WechatCode.HEADER_NONCE));
        req.setSignature(this.getHeader(headerMap, WechatCode.HEADER_SIGNATURE));
        req.setTimestamp(this.getHeader(headerMap, WechatCode.HEADER_TIMESTAMP));

        DaxResult<WechatCallbackParseResp> result = wechatChannelClient.parsePayCallback(req);
        if (result.getCode() != 0 || Objects.isNull(result.getData()) || !result.getData().isVerified()) {
            WechatCallbackParseResp failResp = result.getData();
            // 失败原因按子应用回传的 failType 细分, 未知类型回退统一文案
            String failMsg = WechatCallbackFailMsg.build("微信支付回调", failResp);
            log.error("微信支付回调处理失败: channelMchNo={}, isv={}, failType={}, failMsg={}",
                    channelMchNo, isv, Objects.isNull(failResp) ? null : failResp.getFailType(), failMsg);
            CallbackData failData = new CallbackData();
            Map<String, Object> notify = new HashMap<>();
            notify.put("body", body);
            notify.put("headers", headerMap);
            if (Objects.nonNull(failResp)) {
                if (StrUtil.isNotBlank(failResp.getFailType())) {
                    notify.put("failType", failResp.getFailType());
                }
                if (StrUtil.isNotBlank(failResp.getNotifyId())) {
                    notify.put("notifyId", failResp.getNotifyId());
                }
                if (StrUtil.isNotBlank(failResp.getEventType())) {
                    notify.put("eventType", failResp.getEventType());
                }
            }
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg(failMsg);
            payCallbackRecordService.savePay(channelMchNo, failData);
            return WechatCode.NOTIFY_FAIL;
        }

        // 4. 构建回调数据交由框架处理
        // 构建动作(含时间解析)移入 try: 构建异常同样落 EXCEPTION 回调记录并应答失败, 不让整笔回调直接抛给容器
        WechatCallbackParseResp resp = result.getData();
        CallbackData callbackData = new CallbackData();
        Map<String, Object> notify = new HashMap<>();
        notify.put("body", body);
        notify.put("outTradeNo", resp.getOutTradeNo());
        notify.put("transactionId", resp.getTransactionId());
        notify.put("tradeState", resp.getTradeState());
        notify.put("successTime", resp.getSuccessTime());
        try {
            callbackData = this.buildCallbackData(resp);
            callbackData.setCallbackData(notify);
            payCallbackService.payCallbackIfFinal(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 原样上抛, 由控制器应答 HTTP 500 触发微信重发(微信 v3 仅非 2xx 才重试)
            throw e;
        } catch (Exception e) {
            // 构建失败时 tradeNo 可能为空, 用报文中的商户订单号兜底, 保证异常记录可追溯
            log.error("微信支付回调业务处理失败: tradeNo={}",
                    StrUtil.blankToDefault(callbackData.getTradeNo(), resp.getOutTradeNo()), e);
            callbackData.setCallbackData(notify);
            if (StrUtil.isBlank(callbackData.getTradeNo())) {
                callbackData.setTradeNo(resp.getOutTradeNo());
            }
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return WechatCode.NOTIFY_FAIL;
        }
        payCallbackRecordService.savePay(channelMchNo, callbackData);
        return callbackData.getCallbackStatus() == CallbackStatusEnum.FAIL
                ? WechatCode.NOTIFY_FAIL : WechatCode.NOTIFY_SUCCESS;
    }

    /// 构建框架回调数据
    private CallbackData buildCallbackData(WechatCallbackParseResp resp) {
        CallbackData data = new CallbackData();
        data.setTradeNo(resp.getOutTradeNo());
        data.setOutTradeNo(resp.getTransactionId());
        data.setAmount(resp.getAmount());
        if (StrUtil.isNotBlank(resp.getSuccessTime())) {
            data.setFinishTime(this.parseSuccessTime(resp.getSuccessTime()));
        }
        // 交易状态映射
        if (Objects.equals(WechatCode.TRADE_STATE_SUCCESS, resp.getTradeState())
                || Objects.equals(WechatCode.TRADE_STATE_REFUND, resp.getTradeState())) {
            data.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        } else {
            data.setTradeStatus(resp.getTradeState());
            data.setCallbackErrorMsg("微信回调状态非成功: " + resp.getTradeState());
        }
        // 买家 openid 写入 buyerId，供事后风控补录（不用通道内部 userId）
        data.setBuyerId(resp.getOpenid());
        return data;
    }

    /// 解析微信支付成功时间
    ///
    /// 微信 v3 回调 success_time 为 RFC3339 带时区偏移(如 `2026-07-06T11:15:48+08:00`), 自带偏移可直接解析;
    /// 无偏移字面量按东八区兜底。解析失败记 warn 并返回 null, 不打断支付成功回调入账链路。
    private OffsetDateTime parseSuccessTime(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        String trimmed = text.trim();
        try {
            // 带偏移(RFC3339)直接解析
            return OffsetDateTime.parse(trimmed);
        } catch (DateTimeParseException ignored) {
            // 无偏移时按东八区字面量兜底
        }
        try {
            // 无时区字面量先按本地时间接住再附加 +08:00, 避免 OffsetDateTime.parse 缺偏移必抛异常
            return LocalDateTime.parse(trimmed.replace(' ', 'T')).atOffset(ZoneOffset.ofHours(8));
        } catch (Exception e) {
            log.warn("微信支付回调成功时间解析失败, 忽略完成时间: successTime={}", text);
            return null;
        }
    }

    /// 获取 header(大小写兼容)
    private String getHeader(Map<String, String> headerMap, String name) {
        String value = headerMap.get(name);
        return Objects.nonNull(value) ? value : headerMap.get(name.toLowerCase());
    }
}
