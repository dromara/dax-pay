package cn.daxpay.open.channel.douyin.service.callback;

import cn.daxpay.open.channel.douyin.client.DouyinChannelClient;
import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.client.req.DouyinCallbackParseReq;
import cn.daxpay.open.channel.douyin.client.resp.DouyinCallbackParseResp;
import cn.daxpay.open.channel.douyin.code.DouyinPayCode;
import cn.daxpay.open.channel.douyin.dao.direct.DouyinDirectChannelMerchantManager;
import cn.daxpay.open.channel.douyin.entity.direct.DouyinDirectChannelMerchant;
import cn.daxpay.open.channel.douyin.entity.direct.DouyinDirectKeyConfig;
import cn.daxpay.open.channel.douyin.service.direct.DouyinDirectKeyConfigService;
import cn.daxpay.open.channel.douyin.util.DouyinDateUtil;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # 抖音支付回调处理服务
///
/// 抖音异步通知 → 主应用接收原始 header + body → 按 channelMchNo 组装凭证 →
/// 转发到子应用(channel-one)用 NotificationParser 验签解密 →
/// 构建 [CallbackData] 交由 [PayCallbackService] 更新订单状态。
///
/// 主应用零 SDK 依赖, 验签能力集中在 channel-one。
@Slf4j
@Service
@RequiredArgsConstructor
public class DouyinPayCallbackService {

    /// 验签失败报文预览长度上限(字符)
    private static final int REJECT_PREVIEW_MAX = 200;

    private final DouyinChannelClient douyinChannelClient;
    private final DouyinDirectKeyConfigService keyConfigService;
    private final DouyinDirectChannelMerchantManager channelMerchantManager;
    private final PayCallbackService payCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 支付回调处理
    public String payHandle(String mchNo, String channelMchNo, HttpServletRequest request) {
        // 1. 提取回调原始数据
        String body = JakartaServletUtil.getBody(request);
        Map<String, String> headerMap = JakartaServletUtil.getHeaderMap(request);

        // 2. 组装凭证(回调验签只需 mchId/serial/privateKey/encryptKey, 不需 douyinAppId)
        DouyinSdkCredential credential = this.buildCredential(mchNo, channelMchNo);

        // 3. 转发到子应用验签
        DouyinCallbackParseResp resp = this.parsePayCallback(credential, body, headerMap);
        if (Objects.isNull(resp) || !resp.isVerified()) {
            log.error("抖音支付回调验签失败: channelMchNo={}", channelMchNo);
            CallbackData failData = new CallbackData();
            // 验签失败只留报文摘要(长度 + 前 200 字符 + header 名), 匿名请求不得把全量报文写入回调记录表
            failData.setCallbackData(this.buildRejectDigest(body, headerMap));
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("抖音支付回调验签失败");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return DouyinPayCode.NOTIFY_FAIL;
        }

        // 4. 构建回调数据交由框架处理
        // 构建动作(含时间解析)移入 try: 构建异常同样落 EXCEPTION 回调记录并应答失败, 不让整笔回调直接抛给容器
        CallbackData callbackData = new CallbackData();
        Map<String, Object> notify = new HashMap<>();
        notify.put("body", body);
        notify.put("outTradeNo", resp.getOutTradeNo());
        notify.put("transactionId", resp.getTransactionId());
        notify.put("tradeState", resp.getTradeState());
        try {
            callbackData = this.buildCallbackData(resp);
            callbackData.setCallbackData(notify);
            payCallbackService.payCallback(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让抖音重发(应答成功会让本次回调被丢弃)
            log.warn("抖音支付回调正在处理中, 应答失败等待抖音重发: tradeNo={}", callbackData.getTradeNo());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return DouyinPayCode.NOTIFY_FAIL;
        } catch (Exception e) {
            // 构建失败时 tradeNo 可能为空, 用报文中的商户订单号兜底, 保证异常记录可追溯
            log.error("抖音支付回调业务处理失败: tradeNo={}",
                    StrUtil.blankToDefault(callbackData.getTradeNo(), resp.getOutTradeNo()), e);
            callbackData.setCallbackData(notify);
            if (StrUtil.isBlank(callbackData.getTradeNo())) {
                callbackData.setTradeNo(resp.getOutTradeNo());
            }
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return DouyinPayCode.NOTIFY_FAIL;
        }
        payCallbackRecordService.savePay(channelMchNo, callbackData);
        return DouyinPayCode.NOTIFY_SUCCESS;
    }

    /// 组装回调验签凭证(只需 mchId + 密钥, 不经过 ConfigAssembler 避免依赖 capability)
    private DouyinSdkCredential buildCredential(String mchNo, String channelMchNo) {
        DouyinDirectKeyConfig keyConfig = keyConfigService.findByChannelMchNo(channelMchNo);
        DouyinDirectChannelMerchant merchant = channelMerchantManager.lambdaQuery()
                .eq(DouyinDirectChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt()
                .orElse(null);
        var credential = new DouyinSdkCredential();
        credential.setMchId(Objects.nonNull(merchant) ? merchant.getDyMchId() : null);
        credential.setMerchantSerialNumber(keyConfig.getMerchantSerialNumber());
        credential.setMerchantPrivateKey(keyConfig.getMerchantPrivateKey());
        credential.setEncryptKey(keyConfig.getEncryptKey());
        return credential;
    }

    /// 转发到子应用验签解析
    private DouyinCallbackParseResp parsePayCallback(DouyinSdkCredential credential,
                                                      String body, Map<String, String> headerMap) {
        DouyinCallbackParseReq req = new DouyinCallbackParseReq();
        req.setCredential(credential);
        req.setBody(body);
        req.setSerial(this.getHeader(headerMap, DouyinPayCode.HEADER_SERIAL));
        req.setNonce(this.getHeader(headerMap, DouyinPayCode.HEADER_NONCE));
        req.setSignature(this.getHeader(headerMap, DouyinPayCode.HEADER_SIGNATURE));
        req.setTimestamp(this.getHeader(headerMap, DouyinPayCode.HEADER_TIMESTAMP));
        DaxResult<DouyinCallbackParseResp> result = douyinChannelClient.parsePayCallback(req);
        if (result.getCode() != 0) {
            log.error("抖音支付回调验签通道调用失败: {}", result.getMsg());
            return null;
        }
        return result.getData();
    }

    /// 构建框架回调数据
    private CallbackData buildCallbackData(DouyinCallbackParseResp resp) {
        CallbackData data = new CallbackData();
        // resp.outTradeNo 是下单时传入的商户订单号 = 平台 tradeNo
        data.setTradeNo(resp.getOutTradeNo());
        // resp.transactionId 是抖音交易号
        data.setOutTradeNo(resp.getTransactionId());
        data.setAmount(resp.getAmount());
        // 支付成功时间(RFC3339/东八区字面量, 解析失败置空, 依赖批内 pay_time 兜底)
        if (Objects.nonNull(resp.getSuccessTime()) && !resp.getSuccessTime().isBlank()) {
            data.setFinishTime(DouyinDateUtil.parseChannelTime(resp.getSuccessTime()));
        }
        // 交易状态映射: 抖音 SUCCESS → 回调 SUCCESS; 其他 → 非成功(触发 fail 处理)
        if (Objects.equals(DouyinPayCode.TRADE_STATE_SUCCESS, resp.getTradeState())) {
            data.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        } else {
            data.setTradeStatus(resp.getTradeState());
            data.setCallbackErrorMsg("抖音回调状态非成功: " + resp.getTradeState());
        }
        return data;
    }

    /// 验签失败报文摘要(保留排查所需的最小信息, 不落全量报文)
    ///
    /// 只取 body 长度、前 [REJECT_PREVIEW_MAX] 字符预览与 header 名列表;
    /// header 值为签名/时间戳等敏感头, 一律不入摘要。
    private Map<String, Object> buildRejectDigest(String body, Map<String, String> headerMap) {
        Map<String, Object> digest = new HashMap<>();
        digest.put("bodyLength", Objects.isNull(body) ? 0 : body.length());
        digest.put("bodyPreview", truncate(body, REJECT_PREVIEW_MAX));
        digest.put("headerNames", new ArrayList<>(headerMap.keySet()));
        return digest;
    }

    /// 截断到上限字符数(不加省略号, 保证不超出落库列宽)
    private static String truncate(String text, int max) {
        return Objects.isNull(text) || text.length() <= max ? text : text.substring(0, max);
    }

    /// 获取 header(大小写兼容)
    private String getHeader(Map<String, String> headerMap, String name) {
        String value = headerMap.get(name);
        return Objects.nonNull(value) ? value : headerMap.get(name.toLowerCase());
    }
}
