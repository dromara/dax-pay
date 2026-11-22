package cn.daxpay.open.payment.unipay.client.service;

import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.unipay.client.result.ConsumerOrderResult;
import cn.daxpay.open.payment.unipay.client.result.ConsumerStoreResult;
import cn.daxpay.open.payment.unipay.client.result.ConsumerStoreStatResult;
import cn.daxpay.open.payment.unipay.client.result.ConsumerSummaryResult;
import cn.daxpay.open.payment.unipay.client.service.ConsumerSessionStore.ConsumerSession;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/// # 消费端订单查询
///
/// 身份由消费端会话令牌解析得到(见 [ConsumerSessionStore]), 控制器校验令牌后把会话身份传入,
/// 查询仅返回脱敏字段: 订单号掩码、金额、时间、门店名、状态。
///
/// 查询口径: 只按 `channel + openId` 过滤, 不按通道应用 appId 过滤——订单的 `channel_app_id`
/// 是通道应用 appId(支付宝为 alipay_direct_app.ali_app_id), 与收银台小程序 appId 可能不同;
/// 微信 openid 是 appId 域内值, 跨应用不会碰撞, 支付宝 userId 跨应用一致, 两者均无需 appId 收窄。
///
/// 聚合口径(常去的店 / 我的汇总): 取该身份最近 1000 笔已支付订单在内存聚合,
/// 避免自定义 SQL 与租户拦截器冲突; 超过 1000 笔的重度用户汇总会有截断, 消费端可接受。
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumerOrderService {

    /// 内存聚合的订单上限
    private static final int AGGREGATE_LIMIT = 1000;

    /// 「常去的店」最多返回门店数
    private static final int VISITED_STORE_LIMIT = 50;

    /// 消费端分页单页最大条数
    private static final int MAX_PAGE_SIZE = 50;

    private final NormalPayOrderManager normalPayOrderManager;
    private final ConsumerStoreService consumerStoreService;

    /// 消费记录分页(storeNo 为空 = 全部门店)
    public PageResult<ConsumerOrderResult> page(PageParam pageParam, ConsumerSession session, String storeNo) {
        // 公开分页防刷: 单页最大 50 条, 页码最小 1
        if (pageParam.getSize() <= 0 || pageParam.getSize() > MAX_PAGE_SIZE) {
            pageParam.setSize(10);
        }
        if (pageParam.getCurrent() < 1) {
            pageParam.setCurrent(1);
        }
        Page<NormalPayOrder> page = normalPayOrderManager.pageByConsumer(
                pageParam, session.channel(), session.openId(), storeNo);
        List<ConsumerOrderResult> records = this.toResults(page.getRecords());
        return new PageResult<ConsumerOrderResult>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(page.getSize())
                .setCurrent(page.getCurrent());
    }

    /// 「我的」页汇总: 到店门店数 / 消费笔数 / 累计金额
    public ConsumerSummaryResult summary(ConsumerSession session) {
        List<NormalPayOrder> orders = normalPayOrderManager.findPaidByConsumer(
                session.channel(), session.openId(), AGGREGATE_LIMIT);
        Set<String> storeNos = new HashSet<>();
        long totalAmount = 0L;
        for (NormalPayOrder order : orders) {
            if (order.getStoreNo() != null && !order.getStoreNo().isBlank()) {
                storeNos.add(order.getStoreNo());
            }
            if (order.getAmount() != null) {
                totalAmount += order.getAmount();
            }
        }
        return new ConsumerSummaryResult()
                .setStoreCount(storeNos.size())
                .setOrderCount(orders.size())
                .setTotalAmount(totalAmount);
    }

    /// 「常去的店」: 按门店聚合最近消费时间 / 笔数 / 金额, 按最近消费倒序
    public List<ConsumerStoreStatResult> visited(ConsumerSession session) {
        List<NormalPayOrder> orders = normalPayOrderManager.findPaidByConsumer(
                session.channel(), session.openId(), AGGREGATE_LIMIT);
        // 订单已按支付时间倒序, 分组保持首次出现顺序 = 最近消费倒序
        Map<String, List<NormalPayOrder>> grouped = new LinkedHashMap<>();
        for (NormalPayOrder order : orders) {
            if (order.getStoreNo() == null || order.getStoreNo().isBlank()) {
                continue;
            }
            grouped.computeIfAbsent(order.getStoreNo(), key -> new ArrayList<>()).add(order);
        }
        Map<String, ConsumerStoreResult> storeMap = consumerStoreService.mapByStoreNos(grouped.keySet());
        List<ConsumerStoreStatResult> results = new ArrayList<>();
        for (Map.Entry<String, List<NormalPayOrder>> entry : grouped.entrySet()) {
            if (results.size() >= VISITED_STORE_LIMIT) {
                break;
            }
            List<NormalPayOrder> storeOrders = entry.getValue();
            ConsumerStoreResult store = storeMap.get(entry.getKey());
            long totalAmount = storeOrders.stream()
                    .mapToLong(order -> order.getAmount() == null ? 0L : order.getAmount())
                    .sum();
            results.add(new ConsumerStoreStatResult()
                    .setStoreNo(entry.getKey())
                    .setStoreName(store == null ? null : store.getStoreName())
                    .setLogoUrl(store == null ? null : store.getLogoUrl())
                    .setAddress(store == null ? null : store.getAddress())
                    .setLastPayTime(storeOrders.getFirst().getPayTime())
                    .setOrderCount(storeOrders.size())
                    .setTotalAmount(totalAmount));
        }
        return results;
    }

    /// 订单实体 → 消费端结果(批量补门店名)
    private List<ConsumerOrderResult> toResults(List<NormalPayOrder> orders) {
        if (orders == null || orders.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> storeNos = new HashSet<>();
        for (NormalPayOrder order : orders) {
            if (order.getStoreNo() != null && !order.getStoreNo().isBlank()) {
                storeNos.add(order.getStoreNo());
            }
        }
        Map<String, ConsumerStoreResult> storeMap = consumerStoreService.mapByStoreNos(storeNos);
        List<ConsumerOrderResult> results = new ArrayList<>(orders.size());
        for (NormalPayOrder order : orders) {
            ConsumerStoreResult store = storeMap.get(order.getStoreNo());
            results.add(new ConsumerOrderResult()
                    .setOrderNo(maskOrderNo(order.getOrderNo()))
                    .setAmount(order.getAmount())
                    .setPayTime(order.getPayTime())
                    .setStoreNo(order.getStoreNo())
                    .setStoreName(store == null ? null : store.getStoreName())
                    .setStatus(order.getStatus()));
        }
        return results;
    }

    /// 订单号掩码: 仅保留后 8 位
    private String maskOrderNo(String orderNo) {
        if (orderNo == null || orderNo.length() <= 8) {
            return orderNo;
        }
        return "****" + orderNo.substring(orderNo.length() - 8);
    }
}
