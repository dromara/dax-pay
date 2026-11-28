package cn.daxpay.open.payment.trade.order.service;

import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.result.GatewayPayOrderResult;
import cn.daxpay.open.payment.trade.order.result.NormalPayOrderResult;
import cn.daxpay.open.payment.trade.order.result.PayTradeResult;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.function.Consumer;

/// # 交易订单详情组装器
///
/// 列表场景仅单表 Convert；详情场景在此按 tradeType 补对侧字段。
/// - 容器详情 → 补资金凭证字段
/// - 资金详情 → 按 [PayTrade#getTradeType] 加载容器补业务字段
///
/// 供运营端 / 商户端共享（下沉自 payment-admin）
@Component
@RequiredArgsConstructor
public class TradeOrderDetailAssembler {

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager normalPayOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;

    /// 普通支付详情：补资金凭证字段
    public void fillFundOnNormal(NormalPayOrderResult result, Long containerId) {
        if (Objects.isNull(result) || Objects.isNull(containerId)) {
            return;
        }
        PayTrade trade = payTradeManager.findByContainerId(containerId, PayTradeTypeEnum.NORMAL.getCode())
                .orElse(null);
        fillFundOnContainerResult(result, trade);
        // 错误消息读时按请求语言重译(error_key/error_args 优先, 历史单回退 error_msg 原文)
        NormalPayOrder order = normalPayOrderManager.findById(containerId).orElse(null);
        if (Objects.nonNull(order)) {
            fillErrorMsg(order.getErrorKey(), order.getErrorArgs(), result.getErrorMsg(), result::setErrorMsg);
        }
    }

    /// 网关支付详情：补资金凭证字段
    public void fillFundOnGateway(GatewayPayOrderResult result, Long containerId) {
        if (Objects.isNull(result) || Objects.isNull(containerId)) {
            return;
        }
        PayTrade trade = payTradeManager.findByContainerId(containerId, PayTradeTypeEnum.GATEWAY.getCode())
                .orElse(null);
        fillFundOnGatewayResult(result, trade);
        // 错误消息读时按请求语言重译(error_key/error_args 优先, 历史单回退 error_msg 原文)
        GatewayPayOrder order = gatewayPayOrderManager.findById(containerId).orElse(null);
        if (Objects.nonNull(order)) {
            fillErrorMsg(order.getErrorKey(), order.getErrorArgs(), result.getErrorMsg(), result::setErrorMsg);
        }
    }

    /// 资金交易详情：按 tradeType 补容器业务字段
    public void fillContainerOnTrade(PayTradeResult result, PayTrade trade) {
        if (Objects.isNull(result) || Objects.isNull(trade) || Objects.isNull(trade.getContainerId())) {
            return;
        }
        String tradeType = trade.getTradeType();
        // 预授权/代扣/合单等预留形态尚无容器表: 禁止按普通容器兜底(会按 containerId 误读)
        if (!Objects.equals(tradeType, PayTradeTypeEnum.GATEWAY.getCode())
                && !Objects.equals(tradeType, PayTradeTypeEnum.NORMAL.getCode())) {
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR,
                    "pay.error.containerTypeUnsupported", tradeType);
        }
        if (Objects.equals(tradeType, PayTradeTypeEnum.GATEWAY.getCode())) {
            GatewayPayOrder order = gatewayPayOrderManager.findById(trade.getContainerId()).orElse(null);
            if (Objects.nonNull(order)) {
                fillFromGateway(result, order);
            }
            return;
        }
        // 普通支付容器(historical normal)
        NormalPayOrder order = normalPayOrderManager.findById(trade.getContainerId()).orElse(null);
        if (Objects.nonNull(order)) {
            fillFromNormal(result, order);
        }
    }

    /// 普通支付容器详情补充资金凭证字段(tradeNo/outOrderNo/资金状态/可退余额)
    private void fillFundOnContainerResult(NormalPayOrderResult result, PayTrade trade) {
        if (Objects.isNull(trade)) {
            return;
        }
        result.setTradeNo(trade.getTradeNo());
        result.setOutOrderNo(trade.getOutOrderNo());
        result.setFundStatus(trade.getStatus());
        result.setRefundableBalance(trade.getRefundableBalance());
    }

    /// 网关支付容器详情补充资金凭证字段(含关联订单号)
    private void fillFundOnGatewayResult(GatewayPayOrderResult result, PayTrade trade) {
        if (Objects.isNull(trade)) {
            return;
        }
        result.setTradeNo(trade.getTradeNo());
        result.setOutOrderNo(trade.getOutOrderNo());
        result.setFundStatus(trade.getStatus());
        result.setRefundableBalance(trade.getRefundableBalance());
        result.setRelationOrderNo(trade.getRelationOrderNo());
    }

    /// 付款码脱敏: 保留前 6 后 4, 中间以 `*` 填充
    ///
    /// 短码(长度 ≤10)整体掩码, 避免"保留前后"后几乎等于原文;
    /// 付款码为一次性数字串, 详情展示只需人工核对首尾, 不需要完整值。
    private static String maskAuthCode(String authCode) {
        if (authCode == null || authCode.isBlank()) {
            return authCode;
        }
        int length = authCode.length();
        if (length <= 10) {
            return "*".repeat(length);
        }
        return authCode.substring(0, 6) + "*".repeat(length - 10) + authCode.substring(length - 4);
    }

    /// 资金交易详情补充普通支付容器业务字段(产品/通道/买家/过期时间等)
    private void fillFromNormal(PayTradeResult result, NormalPayOrder order) {
        result.setContainerOrderNo(order.getOrderNo());
        result.setBizOrderNo(order.getBizOrderNo());
        // title 不再从容器覆盖: 统一使用 PayTrade 冗余的 title(列表/详情同源)
        result.setContainerStatus(order.getStatus());
        result.setProduct(order.getProduct());
        result.setChannel(order.getChannel());
        result.setMethod(order.getMethod());
        result.setChannelAppId(order.getChannelAppId());
        result.setBuyerId(order.getBuyerId());
        result.setOpenid(order.getOpenid());
        // 付款码详情返回时脱敏(前 6 后 4): 排查核对够用, 不向前端回明文
        result.setAuthCode(maskAuthCode(order.getAuthCode()));
        result.setTradeProduct(order.getTradeProduct());
        result.setTradeWay(order.getTradeWay());
        result.setBankType(order.getBankType());
        fillErrorMsg(order.getErrorKey(), order.getErrorArgs(), order.getErrorMsg(), result::setErrorMsg);
        result.setPayBody(order.getPayBody());
        result.setPayBodyType(order.getPayBodyType());
        result.setProvider(order.getProvider());
        result.setLimitPay(order.getLimitPay());
        result.setTransOrderNo(order.getTransOrderNo());
        result.setPromotionType(order.getPromotionType());
        result.setExpiredTime(order.getExpiredTime());
    }

    /// 资金交易详情补充网关支付容器业务字段(产品/通道/买家/过期时间等)
    private void fillFromGateway(PayTradeResult result, GatewayPayOrder order) {
        result.setContainerOrderNo(order.getOrderNo());
        result.setBizOrderNo(order.getBizOrderNo());
        // title 不再从容器覆盖: 统一使用 PayTrade 冗余的 title(列表/详情同源)
        result.setContainerStatus(order.getStatus());
        result.setProduct(order.getProduct());
        result.setChannel(order.getChannel());
        result.setMethod(order.getMethod());
        result.setChannelAppId(order.getChannelAppId());
        result.setBuyerId(order.getBuyerId());
        result.setOpenid(order.getOpenid());
        result.setTradeProduct(order.getTradeProduct());
        result.setTradeWay(order.getTradeWay());
        result.setBankType(order.getBankType());
        fillErrorMsg(order.getErrorKey(), order.getErrorArgs(), order.getErrorMsg(), result::setErrorMsg);
        result.setPayBody(order.getPayBody());
        result.setPayBodyType(order.getPayBodyType());
        result.setProvider(order.getProvider());
        result.setLimitPay(order.getLimitPay());
        result.setTransOrderNo(order.getTransOrderNo());
        result.setPromotionType(order.getPromotionType());
        result.setExpiredTime(order.getExpiredTime());
    }

    /// 错误消息读时按请求语言重译
    ///
    /// error_key/error_args 命中当前语言则重译, 否则回退库内 error_msg 原文;
    /// 普通容器/网关容器/资金交易三种结果共用, 避免三份重复。
    private static void fillErrorMsg(String errorKey, String errorArgs, String fallback,
                                     Consumer<String> setter) {
        setter.accept(BizErrorMessageUtil.render(errorKey, errorArgs, fallback));
    }
}
