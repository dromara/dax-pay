package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.controller.trade.MchAllocController;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveService;
import cn.daxpay.open.payment.trade.alloc.param.AllocOrderQuery;
import cn.daxpay.open.payment.trade.alloc.param.AllocReceiverLedgerQuery;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MchAllocServiceTest {

    @Test
    void listExportAndReceiversForceCurrentMerchant() {
        var ctx = mock(PaymentContext.class);
        var orders = mock(AllocOrderManager.class);
        var receivers = mock(AllocReceiverArchiveService.class);
        var service = new MchAllocService(orders, null, null, null, null, mock(TransService.class), ctx);
        var controller = new MchAllocController(service, receivers);
        var page = new PageParam(1, 20);
        var query = new AllocOrderQuery().setMchNo("other").setTradeNo("T1");
        var filter = new AllocReceiverLedgerQuery().setMchNo("other").setProduct("alipay");
        assertThrows(BizInfoException.class, () -> service.page(page, query));
        assertThrows(BizInfoException.class, () -> controller.receiverPage(page, filter));
        when(ctx.getMchNo()).thenReturn("M1");
        when(orders.page(page, query)).thenReturn(new Page<AllocOrder>());
        service.page(page, query);
        controller.receiverPage(page, filter);
        verify(receivers).page(page, filter);
        assertEquals("M1", filter.getMchNo());
        assertEquals("alipay", filter.getProduct());
        assertEquals("M1", query.getMchNo());
        assertEquals("T1", query.getTradeNo());
    }
}
