package cn.daxpay.open.payment.trade.runtime.service.close;

import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.result.PayOrderDetailResult.RetryInfo;
import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.exception.config.ConfigErrorException;
import cn.daxpay.open.platform.core.exception.config.ConfigNotEnableException;
import cn.daxpay.open.platform.core.exception.config.ConfigNotExistException;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/// 调度写入仅在交易锁内进行。认领事务独立提交，通道超时或进程退出均不补发同一轮。
@Service
@RequiredArgsConstructor
@Slf4j
public class CloseRetryService {
    private final CloseRetryMapper mapper;
    private final AbnormalOrderManager abnormal;
    private final ChannelMerchantManager merchants;

    /// 只读详情。仅查询当前商户的对应交易，不接管旧单、不返回原始错误信息。
    public RetryInfo describe(PayTrade trade) {
        if (!"processing".equals(trade.getStatus()) || trade.getMchNo() == null || trade.getTradeNo() == null) {
            return null;
        }
        var row = find(trade);
        if (row == null) {
            return null;
        }
        return switch (row.getStatus()) {
            case "waiting" -> new RetryInfo("waiting", null, row.getNextRetryTime());
            case "paused" -> new RetryInfo("paused", "expired", null);
            case "paused_channel" -> new RetryInfo("paused", "channel", null);
            case "paused_evidence" -> new RetryInfo("paused", "evidence", null);
            default -> null;
        };
    }

    private CloseRetry find(PayTrade trade) {
        return mapper.selectOne(Wrappers.<CloseRetry>lambdaQuery()
                .eq(CloseRetry::getTradeNo, trade.getTradeNo()).eq(CloseRetry::getMchNo, trade.getMchNo()));
    }

    public boolean channelPaused(PayTrade trade) {
        var row = find(trade);
        return row != null && "paused_channel".equals(row.getStatus());
    }

    static boolean configurationFailure(Throwable error) {
        for (int depth = 0; error != null && depth < 16; depth++, error = error.getCause()) {
            if (error instanceof ConfigNotExistException || error instanceof ConfigNotEnableException
                    || error instanceof ConfigErrorException || error instanceof DataNotExistException) {
                return true;
            }
            if (error instanceof java.io.IOException || error instanceof java.util.concurrent.TimeoutException) {
                return false;
            }
        }
        return false;
    }

    public boolean blocked(PayTrade trade, String channelMchNo) {
        return abnormal.findPendingByTradeNo(trade.getTradeNo()).isPresent()
                || channelMchNo == null
                || merchants.findByMchNoAndChannelMchNo(trade.getMchNo(), channelMchNo).isEmpty();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void pause(PayTrade trade, CloseRetry row) {
        if (row == null) {
            var now = OffsetDateTime.now(ZoneOffset.UTC);
            row = create(trade, now, now);
        }
        var status = abnormal.findPendingByTradeNo(trade.getTradeNo()).isPresent()
                ? "paused_evidence" : "paused_channel";
        mapper.claim(row, row.getRetryStage(), status, null);
        log.warn("超时关单存在待处理异常或原通道商户不可用，已暂停 tradeNo={}", trade.getTradeNo());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CloseRetry loadOrAdopt(PayTrade trade) {
        var row = find(trade);
        if (row != null) {
            return row;
        }
        var history = mapper.history(trade.getTradeNo(), trade.getMchNo());
        if (history == null || history.firstFailure() == null) {
            return null;
        }
        return create(trade, history.firstFailure(), history.lastFailure());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void failed(PayTrade trade, CloseRetry row, Throwable failure) {
        boolean config = configurationFailure(failure);
        if (row == null) {
            var now = OffsetDateTime.now(ZoneOffset.UTC);
            row = create(trade, now, now);
        }
        if (config) {
            mapper.claim(row, row.getRetryStage(), "paused_channel", null);
        }
    }

    private CloseRetry create(PayTrade trade, OffsetDateTime first, OffsetDateTime last) {
        var row = new CloseRetry();
        row.setTradeNo(trade.getTradeNo());
        row.setTradeType(trade.getTradeType());
        row.setMchNo(trade.getMchNo());
        row.setFirstFailureTime(first);
        row.setRetryStage(CloseRetryPolicy.stage(first, last));
        var next = CloseRetryPolicy.next(first, row.getRetryStage());
        if (OffsetDateTime.now(ZoneOffset.UTC).isAfter(first.plusDays(7))) {
            next = null;
        }
        row.setNextRetryTime(next);
        row.setStatus(next == null ? "paused" : "waiting");
        mapper.insert(row);
        if (next == null) {
            log.warn("历史超时关单已暂停，需人工核实 tradeNo={}", trade.getTradeNo());
        }
        return row;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean claim(CloseRetry row) {
        var now = OffsetDateTime.now(ZoneOffset.UTC);
        if (!CloseRetryPolicy.due(row, now)) {
            return false;
        }
        int stage = CloseRetryPolicy.stage(row.getFirstFailureTime(), now);
        var next = CloseRetryPolicy.next(row.getFirstFailureTime(), stage);
        if (mapper.claim(row, stage, next == null ? "paused" : "waiting", next) != 1) {
            return false;
        }
        if (next == null) {
            log.warn("超时关单已到最后复查阶段，未解决请人工核实 tradeNo={}", row.getTradeNo());
        }
        row.setVersion(row.getVersion() + 1);
        row.setRetryStage(stage);
        row.setNextRetryTime(next);
        return true;
    }
}
