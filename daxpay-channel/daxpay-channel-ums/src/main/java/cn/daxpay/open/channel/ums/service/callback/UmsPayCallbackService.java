package cn.daxpay.open.channel.ums.service.callback;

import cn.daxpay.open.channel.ums.client.UmsChannelClient;
import cn.daxpay.open.channel.ums.client.credential.UmsSdkCredential;
import cn.daxpay.open.channel.ums.client.req.UmsCallbackParseReq;
import cn.daxpay.open.channel.ums.client.resp.UmsCallbackParseResp;
import cn.daxpay.open.channel.ums.code.UmsCode;
import cn.daxpay.open.channel.ums.service.direct.UmsDirectConfigAssembler;
import cn.daxpay.open.channel.ums.util.UmsDateUtil;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # 银联商务支付回调处理服务
///
/// 银联商务异步通知 → 主应用接收 → 按 channelMchNo 组装凭证 →
/// 转发到子应用验签(MD5/SHA256 字典序) →
/// 构建 [CallbackData] 交由 [PayCallbackService] 更新订单状态。
///
/// 银联商务回调为 JSON POST body, 嵌套对象(如 billPayment)转为 JSON 字符串参与验签。
@Slf4j
@Service
@RequiredArgsConstructor
public class UmsPayCallbackService {

    private final UmsChannelClient umsChannelClient;
    private final UmsDirectConfigAssembler configAssembler;
    private final PayCallbackService payCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 支付回调处理
    public String payHandle(String mchNo, String channelMchNo, HttpServletRequest request) {
        // 1. 提取回调参数(JSON body → Map<String,String>, 嵌套对象转 JSON 字符串)
        Map<String, String> params = this.extractParams(request);
        Map<String, Object> notify = new HashMap<>(params);

        // 2. 组装凭证
        UmsSdkCredential credential = configAssembler.buildConfig(mchNo, channelMchNo, null);

        // 3. 转发到子应用验签
        UmsCallbackParseReq req = new UmsCallbackParseReq();
        req.setCredential(credential);
        req.setParams(params);
        DaxResult<UmsCallbackParseResp> result = umsChannelClient.parsePayCallback(req);
        if (result.getCode() != 0 || Objects.isNull(result.getData()) || !result.getData().isVerified()) {
            log.error("银联商务支付回调验签失败: channelMchNo={}", channelMchNo);
            CallbackData failData = new CallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("银联商务支付回调验签失败");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return UmsCode.NOTIFY_FAIL;
        }

        // 4. 构建回调数据交由框架处理
        UmsCallbackParseResp resp = result.getData();
        CallbackData callbackData = this.buildCallbackData(resp);
        notify.put("outTradeNo", resp.getOutTradeNo());
        notify.put("targetOrderId", resp.getTargetOrderId());
        notify.put("tradeStatus", resp.getTradeStatus());
        callbackData.setCallbackData(notify);
        try {
            payCallbackService.payCallback(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让银联商务重发(应答成功会让本次回调被丢弃)
            log.warn("银联商务支付回调正在处理中, 应答失败等待银联商务重发: tradeNo={}", callbackData.getTradeNo());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return UmsCode.NOTIFY_FAIL;
        } catch (Exception e) {
            log.error("银联商务支付回调业务处理失败: tradeNo={}", callbackData.getTradeNo(), e);
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return UmsCode.NOTIFY_FAIL;
        }
        payCallbackRecordService.savePay(channelMchNo, callbackData);
        return UmsCode.NOTIFY_SUCCESS;
    }

    /// 从 HttpServletRequest 提取回调参数
    ///
    /// 银联商务回调为 JSON POST body, 嵌套对象(如 billPayment)的值转为 JSON 字符串,
    /// 保证验签时所有参数都参与拼接。
    private Map<String, String> extractParams(HttpServletRequest request) {
        String body = JakartaServletUtil.getBody(request);
        Map<String, String> params = new HashMap<>();
        if (StrUtil.isBlank(body)) {
            return params;
        }
        JSONObject json = JSONUtil.parseObj(body);
        for (String key : json.keySet()) {
            Object value = json.get(key);
            if (Objects.nonNull(value)) {
                if (value instanceof CharSequence) {
                    params.put(key, value.toString());
                } else {
                    params.put(key, JSONUtil.toJsonStr(value));
                }
            }
        }
        return params;
    }

    /// 构建框架回调数据
    private CallbackData buildCallbackData(UmsCallbackParseResp resp) {
        CallbackData data = new CallbackData();
        // resp.outTradeNo 是支付时传入的 billNo/merOrderId = 平台 tradeNo
        data.setTradeNo(resp.getOutTradeNo());
        // resp.targetOrderId 是第三方交易号
        data.setOutTradeNo(resp.getTargetOrderId());
        data.setAmount(resp.getAmount());
        // 完成时间(银联商务返回东八区本地时间, 由 UmsDateUtil 解析为带偏移的 OffsetDateTime)
        data.setFinishTime(UmsDateUtil.parseCst(resp.getFinishTime()));
        // 交易状态映射
        data.setTradeStatus(this.mapStatus(resp.getTradeStatus()));
        // 聚合扫码(一码多付): 回调带回支付厂商(targetSys), 交由框架按实际钱包回填 provider
        data.setProvider(mapActualProvider(resp.getTargetSys()));
        return data;
    }

    /// 银联商务支付厂商(targetSys) → 平台付款钱包
    ///
    /// 银联商务为聚合通道, 扫码下单时底层钱包由用户扫码决定, 实付钱包只能在回调/查单的
    /// targetSys 中带回。码值域见子应用响应注释: Alipay / WXPay / UnionPay / ACP / UAC,
    /// 其中 ACP / UAC 无明确钱包语义证据, 保持 null(不回填, 沿用下单时的 provider), 不做猜测。
    private static PayProviderEnum mapActualProvider(String targetSys) {
        if (StrUtil.isBlank(targetSys)) {
            return null;
        }
        return switch (targetSys.trim().toUpperCase()) {
            case "ALIPAY" -> PayProviderEnum.ALIPAY;
            case "WXPAY" -> PayProviderEnum.WECHAT;
            case "UNIONPAY" -> PayProviderEnum.UNION_PAY;
            default -> null;
        };
    }

    /// 统一状态码 → CallbackStatusEnum
    ///
    /// CallbackStatusEnum 只有 SUCCESS / FAIL, 非成功状态直接传原始值,
    /// 框架按非 SUCCESS 处理(不会误判为支付成功)。
    private String mapStatus(String tradeStatus) {
        if (UmsCode.TRADE_STATUS_SUCCESS.equals(tradeStatus)) {
            return CallbackStatusEnum.SUCCESS.getCode();
        }
        // 非成功状态直接传原始值
        return tradeStatus;
    }
}
