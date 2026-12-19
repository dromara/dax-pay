package cn.daxpay.open.payment.trade.record.service;

import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.notice.result.MchNoticeTaskResult;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.dao.RefundOrderManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.entity.RefundOrder;
import cn.daxpay.open.payment.trade.record.result.PayCallbackRecordResult;
import cn.daxpay.open.payment.trade.transfer.dao.TransferTradeManager;
import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/// 批量定位通知和回调对应的原交易。商户号、交易类型和业务单号必须同时匹配。
@Component
@RequiredArgsConstructor
public class TradeBizLocator {

    private final PayTradeManager payTrades;
    private final NormalPayOrderManager normalOrders;
    private final GatewayPayOrderManager gatewayOrders;
    private final RefundOrderManager refunds;
    private final TransferTradeManager transfers;
    private final AllocOrderManager allocations;

    private record Key(String mchNo, String type, String no) {}
    private record Target(String type, Long id) {}
    private record Container(String mchNo, String type, Long id) {}

    /// 通知的 bizId 已经是目标主键。必须在事件码翻译前核对类型、归属和单号。
    public void fillNotices(List<MchNoticeTaskResult> records) {
        var rows = records.stream().filter(r -> r.getBizId() != null && StrUtil.isAllNotBlank(
                r.getMchNo(), r.getBizNo(), r.getEvent())).toList();
        if (rows.isEmpty()) return;
        Map<Key, Target> targets = new HashMap<>();
        var ids = rows.stream().filter(r -> r.getEvent().startsWith("pay."))
                .map(MchNoticeTaskResult::getBizId).collect(Collectors.toSet());
        if (!ids.isEmpty()) {
            normalOrders.findAllByIds(ids).forEach(order -> targets.put(
                    new Key(order.getMchNo(), "pay", order.getOrderNo()), new Target("normal", order.getId())));
            gatewayOrders.findAllByIds(ids).forEach(order -> targets.put(
                    new Key(order.getMchNo(), "pay", order.getOrderNo()), new Target("gateway", order.getId())));
        }
        var keys = rows.stream().map(r -> new Key(r.getMchNo(), StrUtil.subBefore(r.getEvent(), ".", false),
                r.getBizNo())).toList();
        fillOtherTrades(keys, targets);
        for (int i = 0; i < rows.size(); i++) {
            Target target = targets.get(keys.get(i));
            var row = rows.get(i);
            if (target != null && row.getBizId().equals(target.id())) {
                row.setBizType(target.type());
            }
        }
    }

    /// 支付回调存资金交易号，退款、分账、转账分别存本业务单号。
    public void fillCallbacks(List<PayCallbackRecordResult> records) {
        var keys = records.stream().filter(r -> StrUtil.isAllNotBlank(r.getMchNo(), r.getCallbackType(), r.getTradeNo()))
                .map(r -> new Key(r.getMchNo(), r.getCallbackType(), r.getTradeNo())).toList();
        if (keys.isEmpty()) return;
        Map<Key, Target> targets = new HashMap<>();
        Set<String> payNos = numbers(keys, "pay");
        if (!payNos.isEmpty()) {
            List<PayTrade> trades = payTrades.findByTradeNos(payNos);
            var normalIds = containerIds(trades, "normal");
            var gatewayIds = containerIds(trades, "gateway");
            var containers = new java.util.HashSet<Container>();
            if (!normalIds.isEmpty()) {
                normalOrders.findAllByIds(normalIds).forEach(o ->
                        containers.add(new Container(o.getMchNo(), "normal", o.getId())));
            }
            if (!gatewayIds.isEmpty()) {
                gatewayOrders.findAllByIds(gatewayIds).forEach(o ->
                        containers.add(new Container(o.getMchNo(), "gateway", o.getId())));
            }
            for (var trade : trades) {
                if (containers.contains(new Container(trade.getMchNo(), trade.getTradeType(), trade.getContainerId()))) {
                    targets.put(new Key(trade.getMchNo(), "pay", trade.getTradeNo()),
                            new Target(trade.getTradeType(), trade.getContainerId()));
                }
            }
        }
        fillOtherTrades(keys, targets);
        for (var row : records) {
            Target target = targets.get(new Key(row.getMchNo(), row.getCallbackType(), row.getTradeNo()));
            if (target != null) {
                row.setBizType(target.type()).setBizId(target.id());
            }
        }
    }

    private Set<Long> containerIds(List<PayTrade> trades, String type) {
        return trades.stream().filter(t -> type.equals(t.getTradeType())).map(PayTrade::getContainerId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
    }

    private Set<String> numbers(List<Key> keys, String type) {
        return keys.stream().filter(key -> type.equals(key.type())).map(Key::no).collect(Collectors.toSet());
    }

    private void fillOtherTrades(List<Key> keys, Map<Key, Target> targets) {
        var refundNos = numbers(keys, "refund");
        if (!refundNos.isEmpty()) {
            refunds.findAllByFields(RefundOrder::getRefundNo, refundNos).forEach(order ->
                    targets.put(new Key(order.getMchNo(), "refund", order.getRefundNo()), new Target("refund", order.getId())));
        }
        var transferNos = numbers(keys, "transfer");
        if (!transferNos.isEmpty()) {
            transfers.findAllByFields(TransferTrade::getTradeNo, transferNos).forEach(trade ->
                    targets.put(new Key(trade.getMchNo(), "transfer", trade.getTradeNo()), new Target("transfer", trade.getId())));
        }
        var allocNos = numbers(keys, "alloc");
        if (!allocNos.isEmpty()) {
            allocations.findAllByFields(AllocOrder::getAllocNo, allocNos).forEach(order ->
                    targets.put(new Key(order.getMchNo(), "alloc", order.getAllocNo()), new Target("alloc", order.getId())));
        }
    }
}
