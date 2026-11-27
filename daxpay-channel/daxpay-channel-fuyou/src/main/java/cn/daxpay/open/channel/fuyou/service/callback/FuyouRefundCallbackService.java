package cn.daxpay.open.channel.fuyou.service.callback;

import cn.daxpay.open.channel.fuyou.client.resp.FuyouCallbackParseResp;
import cn.daxpay.open.channel.fuyou.dao.isv.FuyouIsvKeyConfigManager;
import cn.daxpay.open.channel.fuyou.entity.isv.FuyouIsvKeyConfig;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.runtime.bo.RefundCallbackData;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.service.callback.RefundCallbackService;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # 富友退款回调处理服务
///
/// 富友退款异步通知 → 主应用接收 `req` 参数 → 转发子应用验签与解析 →
/// 构建 [RefundCallbackData] 交由 [RefundCallbackService] 更新退款单状态。
///
/// 富友退款回调用 mchnt_order_no 作为退款单标识, 主应用据此作为 refundNo 反查退款单。
@Slf4j
@Service
@RequiredArgsConstructor
public class FuyouRefundCallbackService {

    private final FuyouPayCallbackService fuyouPayCallbackService;
    private final FuyouIsvKeyConfigManager fuyouIsvKeyConfigManager;
    private final RefundCallbackService refundCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 退款回调处理(服务商模式 FUYOU_PAY)
    public String refundHandle(String channelMchNo, String reqParam) {
        return refundHandle(channelMchNo, reqParam, ProductEnum.FUYOU_PAY.getCode());
    }

    /// 退款回调处理(按产品取密钥行验签)
    ///
    /// 服务商模式(FUYOU_PAY)与合作方模式(FUYOU_PARTNER)回调报文同为 form `req` 参数(URL 编码 XML),
    /// 验签公钥按产品对应密钥行获取, 故以 product 参数区分。
    public String refundHandle(String channelMchNo, String reqParam, String product) {
        Map<String, Object> notify = new HashMap<>();
        notify.put("req", reqParam);
        if (StrUtil.isBlank(reqParam)) {
            log.error("富友退款回调: req 参数为空");
            RefundCallbackData failData = new RefundCallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("富友退款回调: req 参数为空");
            payCallbackRecordService.saveRefund(channelMchNo, failData);
            return FuyouPayCallbackService.RESP_FAIL;
        }
        FuyouIsvKeyConfig keyConfig = fuyouIsvKeyConfigManager.findByProduct(product)
                .orElse(null);
        if (Objects.isNull(keyConfig) || StrUtil.isBlank(keyConfig.getPublicKey())) {
            log.error("富友退款回调: 服务商密钥未配置, 无法验签, product={}", product);
            RefundCallbackData failData = new RefundCallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("富友退款回调: 服务商密钥未配置");
            payCallbackRecordService.saveRefund(channelMchNo, failData);
            return FuyouPayCallbackService.RESP_FAIL;
        }

        FuyouCallbackParseResp resp = fuyouPayCallbackService.parse(reqParam, keyConfig.getPublicKey(), true);
        if (Objects.isNull(resp) || !Boolean.TRUE.equals(resp.getSuccess())) {
            log.error("富友退款回调验签失败");
            RefundCallbackData failData = new RefundCallbackData();
            failData.setCallbackData(notify);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("富友退款回调验签失败");
            payCallbackRecordService.saveRefund(channelMchNo, failData);
            return FuyouPayCallbackService.RESP_FAIL;
        }

        RefundCallbackData callbackData = new RefundCallbackData();
        // mchnt_order_no 作为退款单标识反查退款单
        callbackData.setRefundNo(resp.getOutTradeNo());
        callbackData.setOutRefundNo(resp.getOutRefundNo());
        if (Objects.equals(resp.getTradeStatus(), "SUCCESS")) {
            callbackData.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        } else {
            callbackData.setTradeErrorMsg("富友退款状态非成功: " + resp.getTradeStatus());
        }
        callbackData.setFinishTime(resp.getFinishTime());
        notify.put("outTradeNo", resp.getOutTradeNo());
        notify.put("outRefundNo", resp.getOutRefundNo());
        notify.put("tradeStatus", resp.getTradeStatus());
        callbackData.setCallbackData(notify);
        try {
            refundCallbackService.refundCallback(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让富友重发(应答成功会让本次回调被丢弃)
            log.warn("富友退款回调正在处理中, 应答失败等待富友重发: refundNo={}", callbackData.getRefundNo());
            payCallbackRecordService.saveRefund(channelMchNo, callbackData);
            return FuyouPayCallbackService.RESP_FAIL;
        } catch (Exception e) {
            log.error("富友退款回调业务处理失败: refundNo={}", callbackData.getRefundNo(), e);
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.saveRefund(channelMchNo, callbackData);
            return FuyouPayCallbackService.RESP_FAIL;
        }
        payCallbackRecordService.saveRefund(channelMchNo, callbackData);
        return FuyouPayCallbackService.RESP_SUCCESS;
    }
}
