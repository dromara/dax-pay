package cn.daxpay.open.payment.trade.runtime.service.lookup;

import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/// # 开放 API 单号解析(统一口径)
///
/// 对外查询/同步/关单/退款共用同一套「单号 → 容器 + 资金交易」解析, 避免各入口各写一份:
///
/// - `orderNo`(平台单号): 先按资金交易号(`pay_trade.trade_no`), 未命中再按普通容器单号
///   (`pay_normal_order.order_no`), 最后按网关容器单号(`pay_gateway_order.order_no`);
/// - `bizOrderNo`(商户订单号): 普通容器与网关容器都查; 两表都命中属二义性, 要求传 `orderNo` 精确定位;
/// - `outOrderNo`(通道订单号): 按资金交易查, 多命中同样要求改传 `orderNo`;
/// - 三者可同时传入, 按上述顺序回落, 未命中继续尝试下一个;
/// - 所有查询都带显式商户号条件(不依赖租户拦截器), 定位到资金交易后仍反查容器做归属校验;
/// - 存在容器但没有资金交易(网关预下单未支付)时, 查询返回容器信息, 同步/关单类入口由调用方按
///   「订单未开始支付」处理([#resolveTrade] 直接抛出)。
@Service
@RequiredArgsConstructor
public class PayTradeLookupService {

    private final PayTradeManager payTradeManager;
    private final NormalPayOrderManager normalPayOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;

    /// 定位容器(允许没有资金交易, 查询接口使用)
    public ContainerRef resolveContainer(String mchNo, String orderNo, String bizOrderNo, String outOrderNo) {
        if (StrUtil.isBlank(orderNo) && StrUtil.isBlank(bizOrderNo) && StrUtil.isBlank(outOrderNo)) {
            // 支付: 支付订单号不能都为空
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.orderNoRequired");
        }
        if (StrUtil.isNotBlank(orderNo)) {
            ContainerRef ref = this.resolveByOrderNo(mchNo, orderNo);
            if (Objects.nonNull(ref)) {
                return ref;
            }
        }
        if (StrUtil.isNotBlank(bizOrderNo)) {
            ContainerRef ref = this.resolveByBizOrderNo(mchNo, bizOrderNo);
            if (Objects.nonNull(ref)) {
                return ref;
            }
        }
        if (StrUtil.isNotBlank(outOrderNo)) {
            ContainerRef ref = this.resolveByOutOrderNo(mchNo, outOrderNo);
            if (Objects.nonNull(ref)) {
                return ref;
            }
        }
        // 支付: 支付订单不存在
        throw new DataNotExistException("pay.error.payOrderNotExist");
    }

    /// 定位资金交易(必须存在, 同步/关单/退款使用)
    public PayTrade resolveTrade(String mchNo, String orderNo, String bizOrderNo, String outOrderNo) {
        ContainerRef ref = this.resolveContainer(mchNo, orderNo, bizOrderNo, outOrderNo);
        if (Objects.nonNull(ref.trade())) {
            return ref.trade();
        }
        // 支付: 订单未开始支付
        throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.syncNotStarted");
    }

    /// 按平台单号: 资金交易号 → 普通容器单号 → 网关容器单号
    private ContainerRef resolveByOrderNo(String mchNo, String orderNo) {
        PayTrade trade = payTradeManager.findByTradeNoAndMch(orderNo, mchNo).orElse(null);
        if (Objects.nonNull(trade)) {
            return this.fromTrade(mchNo, trade);
        }
        NormalPayOrder normalOrder = normalPayOrderManager.findByOrderNoAndMch(orderNo, mchNo).orElse(null);
        if (Objects.nonNull(normalOrder)) {
            return this.fromNormal(mchNo, normalOrder);
        }
        GatewayPayOrder gatewayOrder = gatewayPayOrderManager.findByOrderNoAndMch(orderNo, mchNo).orElse(null);
        if (Objects.nonNull(gatewayOrder)) {
            return this.fromGateway(mchNo, gatewayOrder);
        }
        return null;
    }

    /// 按商户订单号: 普通容器 + 网关容器(两表唯一约束各自是 mch_no + biz_order_no, 需防二义性)
    private ContainerRef resolveByBizOrderNo(String mchNo, String bizOrderNo) {
        NormalPayOrder normalOrder = normalPayOrderManager.findByBizOrderNoAndMch(bizOrderNo, mchNo).orElse(null);
        GatewayPayOrder gatewayOrder = gatewayPayOrderManager.findByBizOrderNoAndMch(bizOrderNo, mchNo).orElse(null);
        if (Objects.nonNull(normalOrder) && Objects.nonNull(gatewayOrder)) {
            // 支付: 该业务订单号存在多笔交易
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.lookup.bizOrderNoAmbiguous");
        }
        if (Objects.nonNull(normalOrder)) {
            return this.fromNormal(mchNo, normalOrder);
        }
        if (Objects.nonNull(gatewayOrder)) {
            return this.fromGateway(mchNo, gatewayOrder);
        }
        return null;
    }

    /// 按通道订单号: 该列非唯一索引, 多命中要求改传平台单号
    private ContainerRef resolveByOutOrderNo(String mchNo, String outOrderNo) {
        List<PayTrade> trades = payTradeManager.findByOutOrderNoAndMch(outOrderNo, mchNo);
        if (trades.isEmpty()) {
            return null;
        }
        if (trades.size() > 1) {
            // 支付: 该通道订单号存在多笔交易
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.lookup.outOrderNoAmbiguous");
        }
        return this.fromTrade(mchNo, trades.getFirst());
    }

    /// 由资金交易反查容器(按 tradeType 分派), 归属校验后再返回
    private ContainerRef fromTrade(String mchNo, PayTrade trade) {
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.NORMAL.getCode())) {
            NormalPayOrder order = normalPayOrderManager.findById(trade.getContainerId()).orElse(null);
            this.assertOwner(order != null ? order.getMchNo() : null, mchNo);
            return new ContainerRef(PayTradeTypeEnum.NORMAL, order, null, trade);
        }
        if (Objects.equals(trade.getTradeType(), PayTradeTypeEnum.GATEWAY.getCode())) {
            GatewayPayOrder order = gatewayPayOrderManager.findById(trade.getContainerId()).orElse(null);
            this.assertOwner(order != null ? order.getMchNo() : null, mchNo);
            return new ContainerRef(PayTradeTypeEnum.GATEWAY, null, order, trade);
        }
        // 预授权/周期代扣/合单子单等不属支付单域: 按支付单不存在处理, 避免跨业务域串查
        // 支付: 支付订单不存在
        throw new DataNotExistException("pay.error.payOrderNotExist");
    }

    /// 普通容器 → 关联资金交易(可能为空: 容器已建但未发起支付)
    private ContainerRef fromNormal(String mchNo, NormalPayOrder order) {
        PayTrade trade = payTradeManager
                .findByContainerIdAndMch(order.getId(), PayTradeTypeEnum.NORMAL.getCode(), mchNo)
                .orElse(null);
        return new ContainerRef(PayTradeTypeEnum.NORMAL, order, null, trade);
    }

    /// 网关容器 → 关联资金交易(可能为空: 预下单后用户尚未选支付方式)
    private ContainerRef fromGateway(String mchNo, GatewayPayOrder order) {
        PayTrade trade = payTradeManager
                .findByContainerIdAndMch(order.getId(), PayTradeTypeEnum.GATEWAY.getCode(), mchNo)
                .orElse(null);
        return new ContainerRef(PayTradeTypeEnum.GATEWAY, null, order, trade);
    }

    /// 归属校验: 号段全局唯一但容器归属必须与调用商户一致
    private void assertOwner(String ownerMchNo, String mchNo) {
        if (!Objects.equals(ownerMchNo, mchNo)) {
            // 支付: 订单不属于当前商户
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.orderNotBelong");
        }
    }

    /// 容器定位结果: 命中哪个容器 + 是否存在资金交易
    ///
    /// `normal` 与 `gateway` 二选一; `trade` 可空(网关预下单未支付时没有资金交易)。
    public record ContainerRef(PayTradeTypeEnum tradeType, NormalPayOrder normal,
                               GatewayPayOrder gateway, PayTrade trade) {

        /// 容器业务态(资金态为空时用于对外状态映射)
        public String containerStatus() {
            if (Objects.nonNull(normal)) {
                return normal.getStatus();
            }
            return Objects.nonNull(gateway) ? gateway.getStatus() : null;
        }
    }
}
