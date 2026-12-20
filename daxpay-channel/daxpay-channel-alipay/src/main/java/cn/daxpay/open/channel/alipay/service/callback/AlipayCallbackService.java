package cn.daxpay.open.channel.alipay.service.callback;

import cn.daxpay.open.channel.alipay.client.AlipayChannelClient;
import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.client.req.AlipayCallbackParseReq;
import cn.daxpay.open.channel.alipay.client.resp.AlipayCallbackParseResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayTransferCallbackParseResp;
import cn.daxpay.open.channel.alipay.service.direct.AlipayDirectConfigAssembler;
import cn.daxpay.open.channel.alipay.service.isv.AlipayIsvConfigAssembler;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.record.service.PayCallbackRecordService;
import cn.daxpay.open.payment.trade.runtime.bo.CallbackData;
import cn.daxpay.open.payment.trade.runtime.bo.RefundCallbackData;
import cn.daxpay.open.payment.trade.runtime.service.PayTradeContainerFields;
import cn.daxpay.open.payment.trade.runtime.service.callback.PayCallbackService;
import cn.daxpay.open.payment.trade.runtime.service.callback.RefundCallbackService;
import cn.daxpay.open.payment.trade.transfer.runtime.service.TransferCallbackService;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// # 支付宝回调处理服务(支付/退款/转账统一入口)
///
/// 支付宝支付、退款与转账共用同一回调端点 `/unipay/callback/{mchNo}/{channelMchNo}/alipay`(无 /pay 后缀,
/// 见 AlipayPayService.buildNotifyUrl / AlipayTransferService.buildNotifyUrl), 通过表单参数区分:
/// - 含 `out_request_no` → 退款回调
/// - 含 `out_biz_no`(且无 out_request_no/out_trade_no) → 转账回调
/// - 否则 → 支付回调
///
/// 流程: 主应用接收原始表单 → 凭 out_trade_no/out_request_no 反查订单(channelMchNo 可加速/校验) →
/// 组装通道凭证(直连/服务商) → 转发子应用验签解析 → 构建 CallbackData/RefundCallbackData 交框架更新订单状态。
/// 主应用零加密代码, 验签与字段解析集中在子应用 dax-pay-channel-one。
///
/// 支付回调的 `trade_status=WAIT_BUYER_PAY` 为待付款中间态(非终态): 验签后记录 IGNORE 回调并应答 success,
/// 订单保持支付中, 后续 `TRADE_SUCCESS` 通知正常流转; 判失败会使订单被误置 FAIL 终态, 真实付款后无法自动翻转。
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayCallbackService {

    private static final String NOTIFY_SUCCESS = "success";
    private static final String NOTIFY_FAIL = "fail";
    /// 支付宝交易状态: 等待买家付款(非终态, 常见于扫码/当面付建单后用户未付款的通知)
    private static final String WAIT_BUYER_PAY = "WAIT_BUYER_PAY";
    /// 未通过验签的报文预览长度上限(字符)
    private static final int REJECT_PREVIEW_MAX = 200;
    /// 单号列宽上限(pay_callback_record.trade_no/out_trade_no 为 varchar(128)/(150), 按最保守的 100 截断)
    private static final int ID_MAX = 100;

    private final AlipayChannelClient alipayChannelClient;
    private final AlipayDirectConfigAssembler alipayDirectConfigAssembler;
    private final AlipayIsvConfigAssembler alipayIsvConfigAssembler;
    private final PayTradeManager payTradeManager;
    private final PayTradeContainerFields payTradeContainerFields;
    private final RefundOrderManager payRefundOrderManager;
    private final PayCallbackService payCallbackService;
    private final RefundCallbackService refundCallbackService;
    private final TransferCallbackService transferCallbackService;
    private final PayCallbackRecordService payCallbackRecordService;

    /// 回调统一处理(自动区分支付/退款/转账)
    ///
    /// @param mchNo        商户号(转账回调凭证组装; 支付/退款凭证反查自订单)
    /// @param channelMchNo 路径上的通道商户号(直连凭证定位; 服务商模式仍以订单 product 为准)
    public String handle(String mchNo, String channelMchNo, HttpServletRequest request) {
        // 1. 提取全部表单参数
        Map<String, String> params = extractFormParams(request);
        if (params.isEmpty()) {
            log.error("支付宝回调: 表单参数为空");
            CallbackData failData = new CallbackData();
            failData.setCallbackData(params);
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("支付宝回调: 表单参数为空");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return NOTIFY_FAIL;
        }

        // 2. 区分支付/退款/转账: 退款含 out_request_no, 转账含 out_biz_no(且无 out_request_no/out_trade_no)
        boolean refund = params.containsKey("out_request_no");
        boolean transfer = !refund && params.containsKey("out_biz_no")
                && !params.containsKey("out_trade_no");
        try {
            if (refund) {
                return handleRefund(channelMchNo, params);
            }
            if (transfer) {
                return handleTransfer(mchNo, channelMchNo, params);
            }
            return handlePay(channelMchNo, params);
        } catch (Exception e) {
            log.error("支付宝回调业务处理失败", e);
            if (refund) {
                RefundCallbackData failData = new RefundCallbackData();
                failData.setCallbackData(params);
                failData.setRefundNo(params.get("out_request_no"));
                failData.setCallbackStatus(CallbackStatusEnum.EXCEPTION);
                failData.setCallbackErrorMsg(e.getMessage());
                payCallbackRecordService.saveRefund(channelMchNo, failData);
            } else if (transfer) {
                CallbackData failData = new CallbackData();
                failData.setCallbackData(params);
                failData.setTradeNo(params.get("out_biz_no"));
                failData.setOutTradeNo(params.get("order_id"));
                failData.setCallbackStatus(CallbackStatusEnum.EXCEPTION);
                failData.setCallbackErrorMsg(e.getMessage());
                payCallbackRecordService.saveTransfer(channelMchNo, failData);
            } else {
                CallbackData failData = new CallbackData();
                failData.setCallbackData(params);
                failData.setTradeNo(params.get("out_trade_no"));
                failData.setCallbackStatus(CallbackStatusEnum.EXCEPTION);
                failData.setCallbackErrorMsg(e.getMessage());
                payCallbackRecordService.savePay(channelMchNo, failData);
            }
            return NOTIFY_FAIL;
        }
    }

    /// 支付回调处理
    private String handlePay(String channelMchNo, Map<String, String> params) {
        // 凭 out_trade_no(平台交易号) 反查凭证; channelMchNo 作直连兜底/一致性校验
        String tradeNo = params.get("out_trade_no");
        AlipaySdkCredential credential = resolveCredentialByTradeNo(tradeNo, channelMchNo);
        if (Objects.isNull(credential)) {
            log.error("支付宝支付回调: 无法解析通道凭证, tradeNo={}, channelMchNo={}", tradeNo, channelMchNo);
            CallbackData failData = new CallbackData();
            // 验签前即失败(匿名可达), 只落报文摘要不落全量报文
            failData.setCallbackData(this.buildRejectDigest(params));
            failData.setTradeNo(truncate(tradeNo, ID_MAX));
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("支付宝支付回调: 无法解析通道凭证");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return NOTIFY_FAIL;
        }
        AlipayCallbackParseResp resp = parse(params, credential, false);
        if (Objects.isNull(resp) || !Boolean.TRUE.equals(resp.getSuccess())) {
            log.error("支付宝支付回调验签失败: tradeNo={}", tradeNo);
            CallbackData failData = new CallbackData();
            // 验签失败只落报文摘要(长度 + 前 200 字符 + 字段名)
            failData.setCallbackData(this.buildRejectDigest(params));
            failData.setTradeNo(truncate(tradeNo, ID_MAX));
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("支付宝支付回调验签失败");
            payCallbackRecordService.savePay(channelMchNo, failData);
            return NOTIFY_FAIL;
        }
        // WAIT_BUYER_PAY 为待付款中间态: 订单保持支付中, 验签通过后忽略并应答 success,
        // 勿进回调状态机被误置失败(与同步路径 PROCESSING 映射、转账回调中间态处理对齐;
        // 若应答 fail 支付宝会按 4m~15h 间隔重发 8 次, 均无意义)
        if (Objects.equals(params.get("trade_status"), WAIT_BUYER_PAY)) {
            log.info("支付宝支付回调为待付款中间态, 忽略: tradeNo={}", tradeNo);
            CallbackData ignoreData = new CallbackData();
            ignoreData.setCallbackData(params);
            ignoreData.setTradeNo(resp.getOutTradeNo());
            ignoreData.setOutTradeNo(resp.getTradeNo());
            ignoreData.setCallbackStatus(CallbackStatusEnum.IGNORE);
            ignoreData.setCallbackErrorMsg("支付宝回调待付款中间态(WAIT_BUYER_PAY), 订单保持支付中");
            payCallbackRecordService.savePay(channelMchNo, ignoreData);
            return NOTIFY_SUCCESS;
        }
        CallbackData callbackData = new CallbackData();
        callbackData.setCallbackData(params);
        callbackData.setTradeNo(resp.getOutTradeNo());
        callbackData.setOutTradeNo(resp.getTradeNo());
        callbackData.setAmount(resp.getAmount());
        if (Objects.equals(resp.getTradeStatus(), "SUCCESS")) {
            callbackData.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        } else {
            callbackData.setCallbackErrorMsg("支付宝回调状态非成功: " + resp.getTradeStatus());
        }
        callbackData.setFinishTime(resp.getFinishTime());
        // 支付宝异步通知 buyer_id 供事后风控补录（不用通道内部 userId）
        String buyerId = params.get("buyer_id");
        if (StrUtil.isBlank(buyerId)) {
            buyerId = params.get("buyer_open_id");
        }
        callbackData.setBuyerId(buyerId);
        try {
            payCallbackService.payCallbackIfFinal(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让支付宝重发(应答成功会让本次回调被丢弃)
            log.warn("支付宝支付回调正在处理中, 应答失败等待支付宝重发: tradeNo={}", callbackData.getTradeNo());
            payCallbackRecordService.savePay(channelMchNo, callbackData);
            return NOTIFY_FAIL;
        }
        payCallbackRecordService.savePay(channelMchNo, callbackData);
        return callbackData.getCallbackStatus() == CallbackStatusEnum.FAIL ? NOTIFY_FAIL : NOTIFY_SUCCESS;
    }

    /// 退款回调处理
    private String handleRefund(String channelMchNo, Map<String, String> params) {
        // out_request_no 为平台退款号, 凭原支付订单号反查凭证
        String refundNo = params.get("out_request_no");
        RefundOrder refundOrder = payRefundOrderManager.findByRefundNo(refundNo).orElse(null);
        if (Objects.isNull(refundOrder)) {
            log.error("支付宝退款回调: 退款单不存在 refundNo={}", refundNo);
            RefundCallbackData failData = new RefundCallbackData();
            // 验签前即失败(匿名可达), 只落报文摘要不落全量报文
            failData.setCallbackData(this.buildRejectDigest(params));
            failData.setRefundNo(truncate(refundNo, ID_MAX));
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("支付宝退款回调: 退款单不存在");
            payCallbackRecordService.saveRefund(channelMchNo, failData);
            return NOTIFY_FAIL;
        }
        AlipaySdkCredential credential = resolveCredentialByTradeNo(refundOrder.getTradeNo(), channelMchNo);
        if (Objects.isNull(credential)) {
            log.error("支付宝退款回调: 无法解析通道凭证, refundNo={}, channelMchNo={}", refundNo, channelMchNo);
            RefundCallbackData failData = new RefundCallbackData();
            // 验签前即失败(匿名可达), 只落报文摘要不落全量报文
            failData.setCallbackData(this.buildRejectDigest(params));
            failData.setRefundNo(truncate(refundNo, ID_MAX));
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("支付宝退款回调: 无法解析通道凭证");
            payCallbackRecordService.saveRefund(channelMchNo, failData);
            return NOTIFY_FAIL;
        }
        AlipayCallbackParseResp resp = parse(params, credential, true);
        if (Objects.isNull(resp) || !Boolean.TRUE.equals(resp.getSuccess())) {
            log.error("支付宝退款回调验签失败: refundNo={}", refundNo);
            RefundCallbackData failData = new RefundCallbackData();
            // 验签失败只落报文摘要(长度 + 前 200 字符 + 字段名)
            failData.setCallbackData(this.buildRejectDigest(params));
            failData.setRefundNo(truncate(refundNo, ID_MAX));
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("支付宝退款回调验签失败");
            payCallbackRecordService.saveRefund(channelMchNo, failData);
            return NOTIFY_FAIL;
        }
        RefundCallbackData callbackData = new RefundCallbackData();
        callbackData.setCallbackData(params);
        callbackData.setRefundNo(refundNo);
        callbackData.setOutRefundNo(resp.getOutRefundNo());
        if (Objects.equals(resp.getTradeStatus(), "SUCCESS")) {
            callbackData.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        } else {
            callbackData.setTradeErrorMsg("支付宝退款回调状态非成功: " + resp.getTradeStatus());
        }
        callbackData.setFinishTime(resp.getFinishTime());
        try {
            refundCallbackService.refundCallback(callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让支付宝重发(应答成功会让本次回调被丢弃)
            log.warn("支付宝退款回调正在处理中, 应答失败等待支付宝重发: refundNo={}", callbackData.getRefundNo());
            payCallbackRecordService.saveRefund(channelMchNo, callbackData);
            return NOTIFY_FAIL;
        }
        payCallbackRecordService.saveRefund(channelMchNo, callbackData);
        return NOTIFY_SUCCESS;
    }

    /// 转账回调处理
    ///
    /// 转账无服务商模式, 凭 path 上的 mchNo + channelMchNo 组装直连凭证(与发起路径
    /// [cn.daxpay.open.channel.alipay.strategy.direct.transfer.AlipayTransferStrategy#buildCredential] 一致, capability=null)。
    /// 状态映射与同步路径([cn.daxpay.open.channel.alipay.service.payment.transfer.AlipayTransferService])对齐:
    /// SUCCESS → success / FAIL·CLOSED → close / DEALING·REFUND·未知 → 直接返回成功应答, 不调
    /// [TransferCallbackService#transferCallback], 避免被 [TransferCallbackService#doTransferCallback]
    /// 对非 success/close 的一律 fail 处理误置失败。
    private String handleTransfer(String mchNo, String channelMchNo, Map<String, String> params) {
        // 转账仅直连, 凭 path 通道商户号组装直连凭证(转账无能力维度, 转账单应用由转账配置显式指定, 此处按 appType 推导验签)
        AlipaySdkCredential credential = alipayDirectConfigAssembler.buildConfig(mchNo, channelMchNo, null, null);
        AlipayTransferCallbackParseResp resp = parseTransfer(params, credential);
        if (Objects.isNull(resp) || !Boolean.TRUE.equals(resp.getSuccess())) {
            log.error("支付宝转账回调验签失败: outBizNo={}", params.get("out_biz_no"));
            CallbackData failData = new CallbackData();
            // 验签失败只落报文摘要(长度 + 前 200 字符 + 字段名)
            failData.setCallbackData(this.buildRejectDigest(params));
            failData.setTradeNo(truncate(params.get("out_biz_no"), ID_MAX));
            failData.setOutTradeNo(truncate(params.get("order_id"), ID_MAX));
            failData.setCallbackStatus(CallbackStatusEnum.FAIL);
            failData.setCallbackErrorMsg("支付宝转账回调验签失败");
            payCallbackRecordService.saveTransfer(channelMchNo, failData);
            return NOTIFY_FAIL;
        }
        String status = resp.getTransferStatus();
        // 中间态(DEALING/REFUND/未知): 直接返回成功应答, 不调 transferCallback(避免被误置失败)
        boolean terminalSuccess = Objects.equals(status, "SUCCESS");
        boolean terminalClose = Objects.equals(status, "FAIL") || Objects.equals(status, "CLOSED");
        if (!terminalSuccess && !terminalClose) {
            log.info("支付宝转账回调中间态, 忽略: outBizNo={}, status={}", resp.getOutBizNo(), status);
            return NOTIFY_SUCCESS;
        }
        CallbackData callbackData = new CallbackData();
        callbackData.setCallbackData(params);
        // 反查字段: outBizNo=平台转账单号 transferNo / orderId=通道转账单号 outTransferNo
        callbackData.setTradeNo(resp.getOutBizNo());
        callbackData.setOutTradeNo(resp.getOrderId());
        callbackData.setFinishTime(resp.getFinishTime());
        if (terminalSuccess) {
            callbackData.setTradeStatus(CallbackStatusEnum.SUCCESS.getCode());
        } else {
            callbackData.setTradeStatus(CallbackStatusEnum.CLOSE.getCode());
            callbackData.setTradeErrorMsg(resp.getFailReason());
        }
        try {
            // transferCallback 内部已落回调记录, 此处不再重复保存
            transferCallbackService.transferCallback(channelMchNo, "alipay", callbackData);
        } catch (CallbackBusyException e) {
            // 抢锁失败: 核心层已置 IGNORE, 原样落库并应答失败让支付宝重发(应答成功会让本次回调被丢弃)
            log.warn("支付宝转账回调正在处理中, 应答失败等待支付宝重发: tradeNo={}", callbackData.getTradeNo());
            payCallbackRecordService.saveTransfer(channelMchNo, callbackData);
            return NOTIFY_FAIL;
        } catch (Exception e) {
            log.error("支付宝转账回调业务处理失败: tradeNo={}", callbackData.getTradeNo(), e);
            callbackData.setCallbackStatus(CallbackStatusEnum.EXCEPTION).setCallbackErrorMsg(e.getMessage());
            payCallbackRecordService.saveTransfer(channelMchNo, callbackData);
            return NOTIFY_FAIL;
        }
        return NOTIFY_SUCCESS;
    }

    /// 转发子应用验签解析(支付/退款)
    private AlipayCallbackParseResp parse(Map<String, String> params, AlipaySdkCredential credential, boolean refund) {
        AlipayCallbackParseReq req = new AlipayCallbackParseReq();
        req.setCredential(credential);
        req.setParams(params);
        var result = refund
                ? alipayChannelClient.parseRefundCallback(req)
                : alipayChannelClient.parsePayCallback(req);
        if (result.getCode() != 0) {
            log.error("支付宝回调: 子应用解析失败: {}", result.getMsg());
            return null;
        }
        return result.getData();
    }

    /// 转发子应用验签解析(转账)
    private AlipayTransferCallbackParseResp parseTransfer(Map<String, String> params, AlipaySdkCredential credential) {
        AlipayCallbackParseReq req = new AlipayCallbackParseReq();
        req.setCredential(credential);
        req.setParams(params);
        var result = alipayChannelClient.parseTransferCallback(req);
        if (result.getCode() != 0) {
            log.error("支付宝转账回调: 子应用解析失败: {}", result.getMsg());
            return null;
        }
        return result.getData();
    }

    /// 凭原支付交易号反查通道凭证(直连/服务商自动分发)
    ///
    /// @param pathChannelMchNo 回调路径上的通道商户号，仅直连订单缺少通道商户号时使用
    AlipaySdkCredential resolveCredentialByTradeNo(String tradeNo, String pathChannelMchNo) {
        if (Objects.isNull(tradeNo) || tradeNo.isBlank()) {
            return null;
        }
        PayTrade trade = payTradeManager.findByTradeNo(tradeNo).orElse(null);
        if (Objects.isNull(trade)) {
            return null;
        }
        // 按 tradeType 分发到对应容器(normal/gateway)读取通道路由字段
        // 与 PayCallbackService.resolveProduct / PayTradeContainerFields.resolve 同范式,
        // 避免硬编码 normalPayOrder 导致 tradeType=gateway 时跨表查不到容器
        PayTradeContainerFields.CredentialFields fields = payTradeContainerFields.resolveCredentialFields(trade);
        if (Objects.isNull(fields)) {
            // 容器记录不存在(含跨容器误查), 附 tradeType 便于排查
            log.warn("支付宝回调: 容器记录不存在, tradeNo={}, tradeType={}, containerId={}",
                    tradeNo, trade.getTradeType(), trade.getContainerId());
            return null;
        }
        // 按支付产品分发: 服务商 / 直连
        if (ProductEnum.ALIPAY_ISV.getCode().equals(fields.product())) {
            // 服务商按订单通道商户快照精确定位授权绑定, 防多绑定时验签取到其他绑定的令牌
            return alipayIsvConfigAssembler.buildOrderConfig(trade.getMchNo(), fields.channelMchNo(), fields.spAppId());
        }
        String channelMchNo = StrUtil.blankToDefault(fields.channelMchNo(), pathChannelMchNo);
        return alipayDirectConfigAssembler.buildReplayConfig(
                trade.getMchNo(), channelMchNo, fields.capability(), fields.channelAppId());
    }

    /// 未通过验签的报文摘要(保留排查所需最小信息, 不落全量表单)
    ///
    /// 匿名回调在验签通过前不得把请求报文字段值写入回调记录表(可被无限写库),
    /// 因此只取参数个数、字段名、报文长度与前 [REJECT_PREVIEW_MAX] 字符预览。
    private Map<String, Object> buildRejectDigest(Map<String, String> params) {
        Map<String, Object> digest = new HashMap<>();
        digest.put("paramCount", params.size());
        digest.put("fieldNames", new ArrayList<>(params.keySet()));
        String text = String.join("&", params.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .toList());
        digest.put("length", text.length());
        digest.put("preview", truncate(text, REJECT_PREVIEW_MAX));
        return digest;
    }

    /// 截断到上限字符数(不加省略号, 保证不超出落库列宽)
    private static String truncate(String text, int max) {
        return Objects.isNull(text) || text.length() <= max ? text : text.substring(0, max);
    }

    /// 提取 request 全部表单参数为 Map<String,String>(多值取首项)
    private Map<String, String> extractFormParams(HttpServletRequest request) {
        Map<String, String[]> paramMap = request.getParameterMap();
        Map<String, String> result = new HashMap<>(paramMap.size());
        for (Map.Entry<String, String[]> entry : paramMap.entrySet()) {
            String[] values = entry.getValue();
            if (Objects.nonNull(values) && values.length > 0) {
                result.put(entry.getKey(), values[0]);
            }
        }
        return result;
    }
}
