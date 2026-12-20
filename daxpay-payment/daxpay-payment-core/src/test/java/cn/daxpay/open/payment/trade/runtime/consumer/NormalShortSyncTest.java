package cn.daxpay.open.payment.trade.runtime.consumer;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.mq.CloseRecoverySyncMessage;
import cn.daxpay.open.payment.trade.runtime.mq.PayArtemisConstants;
import cn.daxpay.open.payment.trade.runtime.service.pay.normal.NormalShortSync;
import cn.daxpay.open.payment.trade.runtime.service.sync.PaySyncService;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.util.Optional;

class NormalShortSyncTest {
    private final PlatformConfigProperties config = new PlatformConfigProperties();
    private final ArtemisTemplateService mq = Mockito.mock(ArtemisTemplateService.class);
    private final NormalShortSync producer = new NormalShortSync(mq, config);
    private final PayTradeManager trades = Mockito.mock(PayTradeManager.class);
    private final PaymentContext context = new PaymentContext();
    private final PaySyncService sync = Mockito.mock(PaySyncService.class);
    private final NormalShortSyncConsumer consumer = new NormalShortSyncConsumer(trades, context, sync, config);

    @Test
    void onlyThreeProbes() {
        producer.scheduleBarcode("T1", "wechat_qr", false);
        producer.scheduleBarcode("T1", "alipay_barcode", true);
        Mockito.verifyNoInteractions(mq);
        producer.scheduleBarcode("T1", "union_barcode", false);
        for (int delay : new int[]{5, 15, 30}) {
            Mockito.verify(mq).sendDelay(PayArtemisConstants.NORMAL_SHORT_SYNC_QUEUE, "T1", delay);
        }
        Mockito.verifyNoMoreInteractions(mq);
    }

    @Test
    void disableAlsoIgnoresQueuedMessages() {
        config.setTradeShortSyncEnabled(false);
        producer.schedule("T1");
        consumer.onMessage("T1");
        config.setTradeSyncEnabled(false).setTradeShortSyncEnabled(true);
        producer.schedule("T1");
        consumer.onMessage("T1");
        Mockito.verifyNoInteractions(mq, trades, sync);
    }

    @Test
    void noImpactOnPaymentWhenBrokerUnavailable() {
        Mockito.doThrow(new IllegalStateException()).when(mq)
                .sendDelay(PayArtemisConstants.NORMAL_SHORT_SYNC_QUEUE, "T1", 5);
        Assertions.assertDoesNotThrow(() -> producer.schedule("T1"));
        Mockito.verify(mq).sendDelay(PayArtemisConstants.NORMAL_SHORT_SYNC_QUEUE, "T1", 5);
        Mockito.verifyNoMoreInteractions(mq);
    }

    @Test
    void skipTerminalAndLateDeliveries() {
        var trade = new PayTrade().setTradeType("normal");
        trade.setCreateTime(OffsetDateTime.now());
        trade.setMchNo("M1");
        Mockito.when(trades.findByTradeNoNotTenant("T1")).thenReturn(Optional.of(trade));
        for (var status : PayFundStatusEnum.values()) {
            if (status != PayFundStatusEnum.PROCESSING) {
                trade.setStatus(status.getCode());
                consumer.onMessage("T1");
            }
        }
        trade.setStatus(PayFundStatusEnum.PROCESSING.getCode());
        trade.setCreateTime(OffsetDateTime.now().minusMinutes(1));
        consumer.onMessage("T1");
        Mockito.verifyNoInteractions(sync);
    }

    @Test
    void probePendingGatewayPayment() {
        var trade = new PayTrade().setTradeType("gateway").setStatus(PayFundStatusEnum.PROCESSING.getCode());
        trade.setCreateTime(OffsetDateTime.now());
        trade.setMchNo("M1");
        Mockito.when(trades.findByTradeNoNotTenant("T1")).thenReturn(Optional.of(trade));
        consumer.onMessage("T1");
        Mockito.verify(sync).syncPayOrderFromJob(trade);
    }

    @Test
    void closeRecoveryUsesItsOwnQueueAndQueriesOlderTrades() {
        var trade = new PayTrade().setTradeType("gateway").setStatus(PayFundStatusEnum.PROCESSING.getCode());
        trade.setCreateTime(OffsetDateTime.now().minusMinutes(30));
        trade.setMchNo("M1");
        Mockito.when(trades.findByTradeNoNotTenant("T1")).thenReturn(Optional.of(trade));
        var fresh = new CloseRecoverySyncMessage("T1", OffsetDateTime.now().minusSeconds(30), CloseTypeEnum.CANCEL);
        var expired = new CloseRecoverySyncMessage("T1", OffsetDateTime.now().minusMinutes(2), CloseTypeEnum.CANCEL);
        try (var json = Mockito.mockStatic(JacksonUtil.class)) {
            json.when(() -> JacksonUtil.toJson(Mockito.argThat((CloseRecoverySyncMessage msg) ->
                    msg.tradeNo().equals("T1") && msg.createdAt().isAfter(fresh.createdAt())
                            && msg.channelAction() == CloseTypeEnum.CANCEL))).thenReturn("fresh");
            json.when(() -> JacksonUtil.toBean("fresh", CloseRecoverySyncMessage.class)).thenReturn(fresh);
            json.when(() -> JacksonUtil.toBean("expired", CloseRecoverySyncMessage.class)).thenReturn(expired);

            producer.scheduleCloseRecovery("T1", CloseTypeEnum.CANCEL);
            for (int delay : new int[]{5, 15, 30}) {
                Mockito.verify(mq).sendDelay(PayArtemisConstants.CLOSE_RECOVERY_SYNC_QUEUE, "fresh", delay);
            }
            Mockito.verifyNoMoreInteractions(mq);
            consumer.onMessage("T1");
            consumer.onCloseRecoveryMessage("expired");
            Mockito.verifyNoInteractions(sync);
            consumer.onCloseRecoveryMessage("fresh");
        }
        Mockito.verify(sync).syncCloseResult(trade, CloseTypeEnum.CANCEL);
        Mockito.verifyNoMoreInteractions(sync);
        Assertions.assertFalse(context.isOpen());
    }

    @Test
    void bindMerchantAndCleanUpEvenOnFailure() {
        var trade = new PayTrade().setTradeType("normal").setStatus(PayFundStatusEnum.PROCESSING.getCode());
        trade.setCreateTime(OffsetDateTime.now());
        trade.setMchNo("M1");
        Mockito.when(trades.findByTradeNoNotTenant("T1")).thenReturn(Optional.of(trade));
        Mockito.when(sync.syncPayOrderFromJob(trade)).thenAnswer(call -> {
            Assertions.assertEquals("M1", context.getMchNo());
            throw new IllegalStateException();
        });
        consumer.onMessage("T1");
        Mockito.verify(sync).syncPayOrderFromJob(trade);
        Assertions.assertFalse(context.isOpen());
    }
}
