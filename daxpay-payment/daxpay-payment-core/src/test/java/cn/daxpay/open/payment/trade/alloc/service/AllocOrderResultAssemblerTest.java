package cn.daxpay.open.payment.trade.alloc.service;

import cn.daxpay.open.payment.trade.alloc.dao.AllocDetailManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.payment.trade.alloc.enums.AllocCapabilityEnum;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.payment.trade.order.result.PayOrderDetailResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 分账订单结果装配器单测
///
/// 覆盖聚合详情场景下按 allocNo 批量回填明细: 多笔分账各自明细正确归组, 无明细的分账单回填空列表。
@ExtendWith(MockitoExtension.class)
class AllocOrderResultAssemblerTest {

    @Mock
    private AllocDetailManager allocDetailManager;

    @Mock
    private AllocCapabilityService capabilities;

    @InjectMocks
    private AllocOrderResultAssembler assembler;

    @Test
    void finishDoesNotGrantMultiAlloc() {
        var detail = new PayOrderDetailResult();
        assembler.fillCapabilities(detail, null);
        verifyNoInteractions(capabilities);
        assertFalse(detail.isFinishAllocSupported());
        assertFalse(detail.isMultiAllocSupported());

        when(capabilities.supports("test", AllocCapabilityEnum.MULTI)).thenReturn(false, true);
        when(capabilities.supports("test", AllocCapabilityEnum.FINISH)).thenReturn(true);
        assembler.fillCapabilities(detail, "test");
        assertTrue(detail.isFinishAllocSupported());
        assertFalse(detail.isMultiAllocSupported());

        assembler.fillCapabilities(detail, "test");
        assertTrue(detail.isMultiAllocSupported());
    }

    @Test
    @DisplayName("多笔分账按 allocNo 各自归组明细, 顺序保持创建时间正序")
    void fillDetailsShouldGroupByAllocNo() {
        AllocOrderResult first = new AllocOrderResult().setAllocNo("A1");
        AllocOrderResult second = new AllocOrderResult().setAllocNo("A2");
        // 明细跨分账单交错返回, 验证按 allocNo 分组而非依赖查询顺序
        when(allocDetailManager.findAllByAllocNos(List.of("A1", "A2"))).thenReturn(List.of(
                new AllocDetail().setAllocNo("A1").setAmount(100L),
                new AllocDetail().setAllocNo("A2").setAmount(300L),
                new AllocDetail().setAllocNo("A1").setAmount(200L)));

        assembler.fillDetails(List.of(first, second));

        assertEquals(2, first.getDetails().size());
        assertEquals(100L, first.getDetails().get(0).getAmount());
        assertEquals(200L, first.getDetails().get(1).getAmount());
        assertEquals("A1", first.getDetails().get(0).getAllocNo());
        assertEquals(1, second.getDetails().size());
        assertEquals(300L, second.getDetails().get(0).getAmount());
        assertEquals("A2", second.getDetails().get(0).getAllocNo());
    }

    @Test
    @DisplayName("无明细的分账单回填空列表")
    void fillDetailsShouldSetEmptyListWhenNoDetails() {
        AllocOrderResult result = new AllocOrderResult().setAllocNo("A3");
        when(allocDetailManager.findAllByAllocNos(List.of("A3"))).thenReturn(List.of());

        assembler.fillDetails(List.of(result));

        assertTrue(result.getDetails().isEmpty());
    }
}
