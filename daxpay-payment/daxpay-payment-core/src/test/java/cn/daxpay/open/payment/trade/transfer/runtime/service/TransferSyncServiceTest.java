package cn.daxpay.open.payment.trade.transfer.runtime.service;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.common.lock.TradeLockKeys;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.record.dao.PaySyncRecordManager;
import cn.daxpay.open.payment.trade.record.entity.PaySyncRecord;
import cn.daxpay.open.payment.trade.transfer.bo.TransferResultBo;
import cn.daxpay.open.payment.trade.transfer.dao.TransferTradeManager;
import cn.daxpay.open.payment.trade.transfer.entity.TransferTrade;
import cn.daxpay.open.platform.common.redis.lock.LockExecutor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 转账同步服务单测
///
/// 覆盖 autoSync 租户上下文装载、LONG_EXPIRE 锁租期与 saveSyncRecord 判空/补 appId。
@ExtendWith(MockitoExtension.class)
class TransferSyncServiceTest {

    @Mock
    private TransferAssistService assistService;

    @Mock
    private TransferTradeManager transferTradeManager;

    @Mock
    private PaySyncRecordManager paySyncRecordManager;

    @Mock
    private LockExecutor lockExecutor;

    @Mock
    private PaymentContext paymentContext;

    @InjectMocks
    private TransferSyncService service;

    @Test
    @DisplayName("autoSync 装载租户上下文后使用 LONG_EXPIRE 锁执行同步")
    void autoSyncShouldBindTenantAndUseLongLock() {
        TransferTrade trade = new TransferTrade()
                .setTradeNo("TR001")
                .setContainerChannel("wechat")
                .setStatus(PayFundStatusEnum.PROCESSING.getCode());
        trade.setId(99L);
        trade.setMchNo("M100");
        when(transferTradeManager.findByTradeNoNotTenant("TR001")).thenReturn(Optional.of(trade));
        doAnswer(inv -> {
            inv.<Runnable>getArgument(0).run();
            return null;
        }).when(paymentContext).runAs(any(Runnable.class));

        service.autoSync("TR001");

        verify(paymentContext).setMchNo("M100");
        verify(lockExecutor).run(
                eq(TradeLockKeys.transferTrade(99L)),
                eq(TradeLockKeys.LONG_EXPIRE),
                eq(TradeLockKeys.LONG_WAIT),
                any(Runnable.class),
                any(Supplier.class));
    }

    @Test
    @DisplayName("autoSync 凭证缺少 mchNo 时直接跳过, 不触发锁")
    void autoSyncBlankMchNoShouldSkip() {
        TransferTrade trade = new TransferTrade().setTradeNo("TR002");
        trade.setId(100L);
        when(transferTradeManager.findByTradeNoNotTenant("TR002")).thenReturn(Optional.of(trade));

        service.autoSync("TR002");

        verifyNoInteractions(paymentContext, lockExecutor);
    }

    @Test
    @DisplayName("saveSyncRecord 在 result.status 为 null 时不抛 NPE 且填充 appId")
    void saveSyncRecordNullStatusShouldNotThrowNpeAndSetAppId() throws Exception {
        TransferTrade trade = new TransferTrade()
                .setTradeNo("TR003")
                .setBizTransferNo("BIZ003")
                .setAppId("APP_01");
        trade.setMchNo("M100");
        TransferResultBo result = new TransferResultBo().setStatus(null);

        Method method = TransferSyncService.class.getDeclaredMethod(
                "saveSyncRecord", String.class, TransferTrade.class, TransferResultBo.class,
                boolean.class, String.class);
        method.setAccessible(true);
        method.invoke(service, "wechat", trade, result, false, null);

        ArgumentCaptor<PaySyncRecord> captor = ArgumentCaptor.forClass(PaySyncRecord.class);
        verify(paySyncRecordManager).save(captor.capture());
        assertNull(captor.getValue().getOutTradeStatus());
        assertEquals("APP_01", captor.getValue().getAppId());
        assertEquals("M100", captor.getValue().getMchNo());
    }
}
