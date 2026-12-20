package cn.daxpay.open.payment.trade.runtime.service.pay.common;

import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.common.util.PayMethodOpenIdSupport;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.enums.unipay.PayBodyTypeEnum;
import cn.hutool.core.util.StrUtil;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

/// 同商户业务号跨容器防重，以及支付送出前的状态认领。
@Service
public class PayOrderGuard {
    private final NormalPayOrderManager normalOrders;
    private final GatewayPayOrderManager gatewayOrders;
    private final PayTradeManager trades;
    private final LockExecutor locks;
    private final JdbcTemplate jdbc;

    public PayOrderGuard(NormalPayOrderManager normalOrders, GatewayPayOrderManager gatewayOrders,
                         PayTradeManager trades, LockExecutor locks, DataSource dataSource) {
        this.normalOrders = normalOrders;
        this.gatewayOrders = gatewayOrders;
        this.trades = trades;
        this.locks = locks;
        this.jdbc = new JdbcTemplate(dataSource);
    }

    /// 两个容器表独立唯一。若 Redis 租期先于建单事务提交结束，数据库事务锁仍保护跨表查重。
    @Transactional(propagation = Propagation.MANDATORY)
    public void checkBusinessNumber(String mchNo, String bizOrderNo, boolean creatingGateway) {
        var locked = jdbc.queryForObject("select pg_try_advisory_xact_lock(hashtextextended(?, 0))",
                Boolean.class, TradeLockKeys.pay(mchNo, bizOrderNo));
        if (!Boolean.TRUE.equals(locked)) {
            throw processing();
        }
        boolean otherOrderExists = creatingGateway
                ? normalOrders.findByBizOrderNoAndMch(bizOrderNo, mchNo).isPresent()
                : gatewayOrders.findByBizOrderNoAndMch(bizOrderNo, mchNo).isPresent();
        if (otherOrderExists) {
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.gateway.bizOrderTypeImmutable");
        }
    }

    public <T> T submit(PayTrade candidate, boolean created, Function<PayTrade, T> pay) {
        return locks.execute(TradeLockKeys.trade(candidate.getId()), TradeLockKeys.LONG_EXPIRE,
                TradeLockKeys.LONG_WAIT, () -> {
                    PayTrade current = trades.findById(candidate.getId())
                            .orElseThrow(() -> new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR,
                                    "pay.error.payOrderNotExist"));
                    String status = current.getStatus();
                    if (PayFundStatusEnum.INIT.getCode().equals(status)) {
                        current.setStatus(PayFundStatusEnum.PROCESSING.getCode());
                        if (!trades.casUpdateStatus(current, Set.of(status))) {
                            throw processing();
                        }
                    } else if (PayFundStatusEnum.PROCESSING.getCode().equals(status)) {
                        if (!created) {
                            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
                        }
                    } else if (PayFundStatusEnum.SUCCESS.getCode().equals(status)) {
                        throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.alreadySuccess");
                    } else {
                        throw new BizInfoException(PayErrorCode.TRADE_CLOSED, "pay.error.pay.failedOrClosed");
                    }
                    return pay.apply(current);
                }, PayOrderGuard::processing);
    }

    /// 只有原付款人可以复用与买家绑定的拉起参数，公开的收银台链接与二维码可继续复用。
    public static void checkBuyer(String method, String bodyType, String savedBuyer, String requestedBuyer) {
        boolean jsapi = PayBodyTypeEnum.JSAPI.getCode().equals(bodyType);
        if (!jsapi && !PayMethodOpenIdSupport.needsOpenId(method)) {
            return;
        }
        if (!jsapi && StrUtil.isBlank(savedBuyer)
                && (PayBodyTypeEnum.LINK.getCode().equals(bodyType) || PayBodyTypeEnum.QR_CODE.getCode().equals(bodyType))) {
            return;
        }
        if (StrUtil.isBlank(savedBuyer) || !Objects.equals(savedBuyer, requestedBuyer)) {
            throw new BizInfoException(PayErrorCode.TRADE_STATUS_ERROR, "pay.error.gateway.channelLocked");
        }
    }

    private static BizInfoException processing() {
        return new BizInfoException(PayErrorCode.TRADE_PROCESSING, "pay.error.pay.processing");
    }
}
