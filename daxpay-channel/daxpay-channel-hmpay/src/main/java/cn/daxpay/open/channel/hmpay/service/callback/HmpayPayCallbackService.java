package cn.daxpay.open.channel.hmpay.service.callback;

import cn.daxpay.open.channel.hmpay.client.HmpayChannelClient;
import cn.daxpay.open.channel.hmpay.client.credential.HmpaySdkCredential;
import cn.daxpay.open.channel.hmpay.client.req.HmpayCallbackParseReq;
import cn.daxpay.open.channel.hmpay.client.resp.HmpayCallbackParseResp;
import cn.daxpay.open.channel.hmpay.dao.isv.HmpayIsvKeyConfigManager;
import cn.daxpay.open.channel.hmpay.entity.isv.HmpayIsvKeyConfig;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # 河马付支付回调处理服务
///
/// 杉德异步通知 → 主应用接收原始 body → 转发子应用用杉德公钥 RSA 验签 →
/// 构建 [CallbackData] 交由 [PayCallbackService] 更新订单状态。
///
/// 主应用不依赖杉德签名实现(SDK 隔离), 验签/解析由子应用 dax-pay-channel-two 承担。
/// 杉德回调成功响应约定为 `success`。
@Slf4j
@Service
@RequiredArgsConstructor
public class HmpayPayCallbackService {

    private static final String NOTIFY_FAIL = "FAIL";
    private static final String NOTIFY_SUCCESS = "success";

    private final HmpayChannelClient hmpayChannelClient;
    private final HmpayIsvKeyConfigManager hmpayIsvKeyConfigManager;
    private final PayCallbackService payCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 支付回调处理
    public String payHandle(String channelMchNo, HttpServletRequest request) {
        // 1. 提取回调原始报文(杉德回调为 form 表单)
        String body = "GET".equals(request.getMethod()) ? request.getQueryString() : JakartaServletUtil.getBody(request);
        Map<String, Object> notify = new HashMap<>();
        notify.put("body", body);

        // 2. 获取服务商公钥(用于子应用验签, 只读查询)
        HmpayIsvKeyConfig keyConfig = hmpayIsvKeyConfigManager
                .findByProduct(ProductEnum.HM_PAY.getCode())
                .orElse(null);
        if (Objects.isNull(keyConfig) || StrUtil.isBlank(keyConfig.getPublicKey())) {
            log.error("河马付支付回调: 服务商公钥未配置, 无法验签");
            CallbackData failData = new CallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("河马付支付回调: 服务商公钥未配置");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return NOTIFY_FAIL;
        }

        // 3. 组装凭证(只需 publicKey)并转发子应用验签解析
        HmpaySdkCredential credential = new HmpaySdkCredential();
        credential.setPublicKey(keyConfig.getPublicKey());
        HmpayCallbackParseReq req = new HmpayCallbackParseReq();
        req.setCredential(credential);
        req.setBody(body);

        DaxResult<HmpayCallbackParseResp> result = hmpayChannelClient.parsePayCallback(req);
        if (result.getCode() != 0 || Objects.isNull(result.getData())
                || !Boolean.TRUE.equals(result.getData().getSuccess())) {
            log.error("河马付支付回调验签/解析失败");
            CallbackData failData = new CallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("河马付支付回调验签/解析失败");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return NOTIFY_FAIL;
        }
        HmpayCallbackParseResp resp = result.getData();

        // 4. 构建 CallbackData 并交由框架更新订单
        CallbackData callbackData = new CallbackData();
        // 平台订单号(杉德 out_order_no 回显 = 下单时传入的 tradeNo)
        callbackData.setTradeNo(resp.getOutTradeNo());
        // 杉德流水号
        callbackData.setOutTradeNo(resp.getTradeNo());
        callbackData.setAmount(resp.getAmount());
        // 杉德仅推送成功通知
        callbackData.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        callbackData.setFinishTime(resp.getFinishTime());
        // 聚合扫码(一码多付): 回调带回实付底层渠道(pay_way_code), 交由框架按实际钱包回填 provider
        callbackData.setProvider(mapActualProvider(resp.getTradeWay()));
        notify.put("outTradeNo", resp.getOutTradeNo());
        notify.put("tradeNo", resp.getTradeNo());
        callbackData.setCallbackData(notify);

        try {
            payCallbackService.payCallback(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让杉德重发(应答成功会让本次回调被丢弃)
            log.warn("河马付支付回调正在处理中, 应答失败等待杉德重发: tradeNo={}", callbackData.getTradeNo());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return NOTIFY_FAIL;
        } catch (Exception e) {
            log.error("河马付支付回调业务处理失败: tradeNo={}", callbackData.getTradeNo(), e);
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return NOTIFY_FAIL;
        }
        payCallbackRecordService.savePay(channelMchNo, callbackData);
        // 5. 杉德要求返回 success 表示接收成功
        return NOTIFY_SUCCESS;
    }

    /// 杉德底层渠道(pay_way_code) → 平台付款钱包
    ///
    /// 河马付为聚合通道, 扫码支付下单时可不指定底层渠道(聚合扫码), 实付钱包只能在回调/查单的
    /// pay_way_code 中带回。码值域与子应用 pay_way_code 一致: WECHAT / ALIPAY / UNIONPAY。
    /// 未识别的码值保持 null(不回填, 沿用下单时的 provider), 不做猜测。
    private static PayProviderEnum mapActualProvider(String payWayCode) {
        if (StrUtil.isBlank(payWayCode)) {
            return null;
        }
        return switch (payWayCode.trim().toUpperCase()) {
            case "WECHAT" -> PayProviderEnum.WECHAT;
            case "ALIPAY" -> PayProviderEnum.ALIPAY;
            case "UNIONPAY" -> PayProviderEnum.UNION_PAY;
            default -> null;
        };
    }
}
