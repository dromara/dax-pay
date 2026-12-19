package cn.daxpay.open.payment.trade.abnormal.service;

import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.runtime.service.sync.TradeSyncService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 异常订单自动复查服务单测
///
/// 覆盖单轮上限与失败推进:
/// - 单轮条数由调用方传入, 透传给候选查询;
/// - 单条通道复查失败不阻断整批, 失败也推进最近复查时间;
/// - 上限为 0 时不查库不触达通道。
@ExtendWith(MockitoExtension.class)
class AbnormalOrderRecheckServiceTest {

    @Mock
    private AbnormalOrderManager abnormalOrderManager;

    @Mock
    private TradeSyncService tradeSyncService;

    private AbnormalOrderRecheckService service;

    @BeforeEach
    void setUp() {
        service = new AbnormalOrderRecheckService(abnormalOrderManager, tradeSyncService);
    }

    @Test
    @DisplayName("单轮上限: 透传批量上限, 失败条目也推进复查时间")
    void recheckPendingPassesLimitAndAdvancesOnFailure() {
        AbnormalOrder first = this.order(1L, "T-1");
        AbnormalOrder second = this.order(2L, "T-2");
        when(abnormalOrderManager.findPendingForRecheck(2)).thenReturn(List.of(first, second));
        // 成功条目显式打桩: 严格桩校验下, 仅给失败条目打桩会把成功调用判为参数不匹配
        doNothing().when(tradeSyncService).syncPayTrade("T-1");
        doThrow(new IllegalStateException("通道异常")).when(tradeSyncService).syncPayTrade("T-2");

        int count = service.recheckPending(2);

        assertEquals(1, count, "一次成功一次失败, 计数只统计成功条数");
        verify(abnormalOrderManager).findPendingForRecheck(2);
        verify(tradeSyncService).syncPayTrade("T-1");
        verify(tradeSyncService).syncPayTrade("T-2");
        verify(abnormalOrderManager).markRechecked(eq(1L), any());
        verify(abnormalOrderManager).markRechecked(eq(2L), any());
    }

    @Test
    @DisplayName("单轮上限: 上限为 0 时不扫描不复查")
    void recheckPendingSkipsWhenLimitNotPositive() {
        assertEquals(0, service.recheckPending(0), "上限为 0 直接返回 0");
        verifyNoInteractions(abnormalOrderManager, tradeSyncService);
    }

    @Test
    @DisplayName("复查时间写入失败时继续后续订单")
    void continuesWhenTimestampUpdateFails() {
        when(abnormalOrderManager.findPendingForRecheck(2))
                .thenReturn(List.of(order(1L, "T-1"), order(2L, "T-2")));
        doThrow(new IllegalStateException("更新失败")).when(abnormalOrderManager).markRechecked(eq(1L), any());
        doNothing().when(abnormalOrderManager).markRechecked(eq(2L), any());
        assertEquals(2, service.recheckPending(2));
        verify(tradeSyncService).syncPayTrade("T-2");
        verify(abnormalOrderManager).markRechecked(eq(2L), any());
    }

    /// 构造待处理异常单
    private AbnormalOrder order(Long id, String tradeNo) {
        AbnormalOrder order = new AbnormalOrder().setTradeNo(tradeNo);
        order.setId(id);
        return order;
    }
}
