package cn.daxpay.open.channel.yeepay.service.callback;

import cn.daxpay.open.channel.yeepay.client.YeepayChannelClient;
import cn.daxpay.open.channel.yeepay.client.credential.YeepaySdkCredential;
import cn.daxpay.open.channel.yeepay.client.req.YeepayCallbackParseReq;
import cn.daxpay.open.channel.yeepay.client.resp.YeepayCallbackParseResp;
import cn.daxpay.open.channel.yeepay.code.YeepayCode;
import cn.daxpay.open.channel.yeepay.service.direct.YeepayDirectConfigAssembler;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # 易宝支付回调处理服务
///
/// 易宝异步通知(form 表单) → 主应用接收 → 按 channelMchNo 组装凭证 →
/// 转发到子应用用 RSA2048 数字信封解密验签 →
/// 构建 [CallbackData] 交由 [PayCallbackService] 更新订单状态。
///
/// 易宝通知含 response(密文) 与 customerIdentification(appKey) 两个 form 参数。
@Slf4j
@Service
@RequiredArgsConstructor
public class YeepayPayCallbackService {

    private final YeepayChannelClient yeepayChannelClient;
    private final YeepayDirectConfigAssembler configAssembler;
    private final PayCallbackService payCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 支付回调处理
    public String payHandle(String mchNo, String channelMchNo, HttpServletRequest request) {
        // 1. 提取易宝通知参数(form 表单: response 密文 + customerIdentification appKey)
        String response = request.getParameter("response");
        String customerIdentification = request.getParameter("customerIdentification");
        Map<String, Object> notify = new HashMap<>();
        notify.put("response", response);
        notify.put("customerIdentification", customerIdentification);

        // 2. 组装凭证
        YeepaySdkCredential credential = configAssembler.buildConfig(mchNo, channelMchNo, null);

        // 3. 转发到子应用解密验签
        YeepayCallbackParseReq req = new YeepayCallbackParseReq();
        req.setCredential(credential);
        req.setResponse(response);
        req.setCustomerIdentification(customerIdentification);
        DaxResult<YeepayCallbackParseResp> result = yeepayChannelClient.parsePayCallback(req);
        if (result.getCode() != 0 || Objects.isNull(result.getData()) || !result.getData().isVerified()) {
            log.error("易宝支付回调验签失败: channelMchNo={}", channelMchNo);
            CallbackData failData = new CallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("易宝支付回调验签失败");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return YeepayCode.NOTIFY_FAIL;
        }

        // 4. 构建回调数据交由框架处理
        YeepayCallbackParseResp resp = result.getData();
        CallbackData callbackData = this.buildCallbackData(resp);
        notify.put("outTradeNo", resp.getOutTradeNo());
        notify.put("targetOrderId", resp.getTargetOrderId());
        notify.put("tradeStatus", resp.getTradeStatus());
        callbackData.setCallbackData(notify);
        try {
            payCallbackService.payCallbackIfFinal(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让易宝重发(应答成功会让本次回调被丢弃)
            log.warn("易宝支付回调正在处理中, 应答失败等待易宝重发: tradeNo={}", callbackData.getTradeNo());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return YeepayCode.NOTIFY_FAIL;
        } catch (Exception e) {
            log.error("易宝支付回调业务处理失败: tradeNo={}", callbackData.getTradeNo(), e);
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return YeepayCode.NOTIFY_FAIL;
        }
        payCallbackRecordService.savePay(channelMchNo, callbackData);
        return YeepayCode.NOTIFY_SUCCESS;
    }

    /// 构建框架回调数据
    private CallbackData buildCallbackData(YeepayCallbackParseResp resp) {
        CallbackData data = new CallbackData();
        // resp.outTradeNo 是支付时传入的 orderId = 平台 tradeNo
        data.setTradeNo(resp.getOutTradeNo());
        // resp.targetOrderId 是易宝 uniqueOrderNo
        data.setOutTradeNo(resp.getTargetOrderId());
        data.setAmount(resp.getAmount());
        // 完成时间(子应用已解析为 OffsetDateTime)
        data.setFinishTime(resp.getFinishTime());
        // 交易状态映射
        data.setTradeStatus(this.mapStatus(resp.getTradeStatus()));
        // 聚合扫码(一码多付): 回调带回底层渠道(targetSys, 子应用取自报文字段 channel),
        // 交由框架按实际钱包回填 provider
        data.setProvider(mapActualProvider(resp.getTargetSys()));
        return data;
    }

    /// 易宝底层渠道(targetSys) → 平台付款钱包
    ///
    /// 易宝为聚合通道, 聚合扫码下单时 channel 可为空(由用户扫码决定), 实付钱包由回调的
    /// targetSys 带回(子应用把报文 channel 写入 targetSys)。码值域见子应用响应注释:
    /// WECHAT / ALIPAY / UNIONPAY / APPLEPAY / ACCOUNTPAY / MEMBERPAY / NCPAY / NET / DCEP;
    /// 平台钱包枚举无对应码值的(苹果支付/账户支付/数字人民币等)保持 null(不回填), 不做猜测。
    private static PayProviderEnum mapActualProvider(String targetSys) {
        if (StrUtil.isBlank(targetSys)) {
            return null;
        }
        return switch (targetSys.trim().toUpperCase()) {
            case "WECHAT" -> PayProviderEnum.WECHAT;
            case "ALIPAY" -> PayProviderEnum.ALIPAY;
            case "UNIONPAY" -> PayProviderEnum.UNION_PAY;
            default -> null;
        };
    }

    /// 统一状态码 → CallbackStatusEnum
    private String mapStatus(String tradeStatus) {
        if (YeepayCode.TRADE_STATUS_SUCCESS.equals(tradeStatus)) {
            return CallbackStatusEnum.SUCCESS.getCode();
        }
        if (YeepayCode.TRADE_STATUS_FAIL.equals(tradeStatus) || YeepayCode.TRADE_STATUS_CLOSED.equals(tradeStatus)) {
            return CallbackStatusEnum.FAIL.getCode();
        }
        // 非成功状态直接传原始值
        return tradeStatus;
    }
}
