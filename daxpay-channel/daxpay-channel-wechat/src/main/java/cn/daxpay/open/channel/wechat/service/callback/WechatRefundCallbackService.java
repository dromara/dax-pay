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
import cn.daxpay.open.payment.trade.runtime.bo.RefundCallbackData;
import cn.daxpay.open.payment.trade.runtime.service.callback.RefundCallbackService;
import cn.daxpay.open.platform.common.json.util.OffsetDateTimeParseUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # 微信退款回调处理服务
///
/// 微信退款异步通知 → 主应用接收 → 组装凭证 → 转发子应用验签 → 更新退款单状态。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatRefundCallbackService {

    private final WechatChannelClient wechatChannelClient;
    private final WechatDirectConfigAssembler wechatDirectConfigAssembler;
    private final WechatIsvConfigAssembler wechatIsvConfigAssembler;
    private final RefundCallbackService refundCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 直连退款回调处理
    public String refundHandle(String mchNo, String channelMchNo, HttpServletRequest request) {
        return this.doRefundHandle(mchNo, channelMchNo, request, false);
    }

    /// 服务商退款回调处理
    public String isvRefundHandle(String mchNo, String channelMchNo, HttpServletRequest request) {
        return this.doRefundHandle(mchNo, channelMchNo, request, true);
    }

    private String doRefundHandle(String mchNo, String channelMchNo, HttpServletRequest request, boolean isv) {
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

        DaxResult<WechatCallbackParseResp> result = wechatChannelClient.parseRefundCallback(req);
        if (result == null || result.getCode() != 0 || result.getData() == null || !result.getData().isVerified()) {
            WechatCallbackParseResp failResp = result == null ? null : result.getData();
            // 失败原因按子应用回传的 failType 细分, 未知类型回退统一文案
            String failMsg = WechatCallbackFailMsg.build("微信退款回调", failResp);
            log.error("微信退款回调处理失败: channelMchNo={}, isv={}, failType={}, failMsg={}",
                    channelMchNo, isv, Objects.isNull(failResp) ? null : failResp.getFailType(), failMsg);
            RefundCallbackData failData = new RefundCallbackData();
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
            payCallbackRecordService.saveRefund(channelMchNo, failData);
            return WechatCode.NOTIFY_FAIL;
        }

        // 4. 构建退款回调数据, 交框架更新退款单状态
        WechatCallbackParseResp resp = result.getData();
        RefundCallbackData callbackData = new RefundCallbackData();
        callbackData.setRelationOrderNo(resp.getOutRefundNo());
        callbackData.setOutRefundNo(resp.getRefundId());
        callbackData.setRefundAmount(resp.getAmount());
        // 状态映射与同步路径(WechatRefundSyncService)对齐
        if (Objects.equals(WechatCode.REFUND_STATUS_SUCCESS, resp.getRefundStatus())) {
            // 退款成功
            callbackData.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
            callbackData.setFinishTime(parseFinishTime(resp.getSuccessTime()));
        } else if (Objects.equals(WechatCode.REFUND_STATUS_CLOSED, resp.getRefundStatus())) {
            // 退款关闭: 映射为平台 CLOSE(资金回滚, 与同步路径一致)
            callbackData.setTradeStatus(CallbackStatusEnum.CLOSE.getCode());
        } else if (Objects.equals(WechatCode.REFUND_STATUS_ABNORMAL, resp.getRefundStatus())) {
            // 退款异常可能继续处理，保留原退款预占。
            callbackData.setTradeErrorMsg("微信退款状态异常: " + resp.getRefundStatus());
        } else {
            // PROCESSING 或其他中间态: 不设 tradeStatus, 框架层忽略不触发结算
            callbackData.setTradeErrorMsg("微信退款状态未终态: " + resp.getRefundStatus());
        }
        Map<String, Object> notify = new HashMap<>();
        notify.put("body", body);
        notify.put("outRefundNo", resp.getOutRefundNo());
        notify.put("refundId", resp.getRefundId());
        notify.put("refundStatus", resp.getRefundStatus());
        callbackData.setCallbackData(notify);
        boolean accepted;
        try {
            ProductEnum product = isv ? ProductEnum.WECHAT_ISV : ProductEnum.WECHAT_PAY;
            accepted = refundCallbackService.refundByRelation(callbackData, mchNo, channelMchNo, product);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 原样上抛, 由控制器应答 HTTP 500 触发微信重发(微信 v3 仅非 2xx 才重试)
            throw e;
        } catch (Exception e) {
            log.error("微信退款回调业务处理失败: refundNo={}", callbackData.getRefundNo(), e);
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.saveRefund(channelMchNo, callbackData);
            return WechatCode.NOTIFY_FAIL;
        }
        payCallbackRecordService.saveRefund(channelMchNo, callbackData);
        // 终态资金矛盾已经留痕，重投不能改变本地结算结果。
        boolean terminalConflict = "error.payment.callback.refundTerminalSuccess".equals(callbackData.getCallbackErrorKey());
        return accepted || terminalConflict ? WechatCode.NOTIFY_SUCCESS : WechatCode.NOTIFY_FAIL;
    }

    /// 使用微信实际完成时间，保留原时间点；缺失或格式无效由结算层兜底。
    private OffsetDateTime parseFinishTime(String value) {
        try {
            if (StrUtil.isBlank(value)) {
                return null;
            }
            return OffsetDateTimeParseUtil.parse(value.trim());
        } catch (RuntimeException e) {
            log.warn("微信退款回调时间无法解析: successTime={}", value);
            return null;
        }
    }

    /// 获取 header(大小写兼容)
    private String getHeader(Map<String, String> headerMap, String name) {
        String value = headerMap.get(name);
        return Objects.nonNull(value) ? value : headerMap.get(name.toLowerCase());
    }
}
