package cn.daxpay.open.channel.ums.strategy;

import cn.daxpay.open.channel.ums.client.UmsChannelClient;
import cn.daxpay.open.channel.ums.client.credential.UmsSdkCredential;
import cn.daxpay.open.channel.ums.client.enums.UmsPayMethod;
import cn.daxpay.open.channel.ums.client.req.UmsCloseReq;
import cn.daxpay.open.channel.ums.client.resp.UmsCloseResp;
import cn.daxpay.open.channel.ums.client.req.UmsPayReq;
import cn.daxpay.open.channel.ums.client.resp.UmsPayResp;
import cn.daxpay.open.channel.ums.service.payment.pay.UmsPayService;
import cn.daxpay.open.channel.ums.service.payment.close.UmsCloseService;
import cn.daxpay.open.channel.ums.strategy.pay.UmsAppCloseStrategy;
import cn.daxpay.open.channel.ums.strategy.pay.UmsAppPayStrategy;
import cn.daxpay.open.channel.ums.strategy.pay.UmsBarcodeCloseStrategy;
import cn.daxpay.open.channel.ums.strategy.pay.UmsBarcodePayStrategy;
import cn.daxpay.open.channel.ums.strategy.refund.UmsAppRefundStrategy;
import cn.daxpay.open.channel.ums.strategy.refund.UmsAppSyncRefundStrategy;
import cn.daxpay.open.channel.ums.strategy.refund.UmsBarcodeRefundStrategy;
import cn.daxpay.open.channel.ums.strategy.refund.UmsBarcodeSyncRefundStrategy;
import cn.daxpay.open.channel.ums.strategy.sync.UmsAppSyncStrategy;
import cn.daxpay.open.channel.ums.strategy.sync.UmsBarcodeSyncStrategy;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.lookup.PayTradeLookupService;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UmsExecutionStrategyTest {

    @Test
    void closeUsesTheQrIdAndReturnsTheActionExecutedByTheChannel() {
        var order = new NormalPayOrder().setPayBody("https://example.invalid/bills/qr-42?source=payment");
        var trade = new PayTrade().setTradeNo("T1");
        trade.setMchNo("M1");
        var lookup = new PayTradeLookupService(null, null, null) {
            @Override
            public ContainerRef resolveContainer(String mchNo, String orderNo, String bizOrderNo, String outOrderNo) {
                assertEquals("M1", mchNo);
                assertEquals("T1", orderNo);
                return new ContainerRef(PayTradeTypeEnum.NORMAL, order, null, trade);
            }
        };
        var channel = (UmsChannelClient) Proxy.newProxyInstance(UmsChannelClient.class.getClassLoader(),
                new Class<?>[]{UmsChannelClient.class}, (proxy, method, args) -> {
                    var request = (UmsCloseReq) args[0];
                    if (request.getMethod() == UmsPayMethod.QRCODE) {
                        assertEquals("qr-42", request.getQrCodeId());
                    } else {
                        assertNull(request.getQrCodeId());
                    }
                    return new DaxResult<>(0, new UmsCloseResp().setOutTradeNo("T1"), "ok");
                });
        var close = new UmsCloseService(channel, lookup);
        var credential = new UmsSdkCredential();
        assertEquals(CloseTypeEnum.CLOSE, close.close(trade, credential, true, UmsPayMethod.QRCODE));
        assertEquals(CloseTypeEnum.CLOSE, close.close(trade, credential, true, UmsPayMethod.ALIPAY_H5));
        assertEquals(CloseTypeEnum.CANCEL, close.close(trade, credential, false, UmsPayMethod.BARCODE));

        order.setPayBody("https://example.invalid/bills/");
        assertThrows(BizInfoException.class, () -> close.close(trade, credential, false, UmsPayMethod.QRCODE));
    }

    @Test
    void barcodeForwardsAuthCodeAndCompletesOnSynchronousSuccess() {
        var channel = (UmsChannelClient) Proxy.newProxyInstance(UmsChannelClient.class.getClassLoader(),
                new Class<?>[]{UmsChannelClient.class}, (proxy, method, args) -> {
                    var request = (UmsPayReq) args[0];
                    assertEquals(UmsPayMethod.BARCODE, request.getMethod());
                    assertEquals("test-code", request.getAuthCode());
                    return new DaxResult<>(0, new UmsPayResp().setTradeStatus("SUCCESS")
                            .setFinishTime("2026-12-01 09:10:11").setOutOrderNo("A1"), "ok");
                });
        var param = new NormalPayParam();
        param.setMethod("union_barcode");
        param.setAuthCode("test-code");
        var result = new UmsPayService(channel, null, null).pay(new PayTrade(), param, new UmsSdkCredential());
        assertTrue(result.isComplete());
        assertEquals("A1", result.getOutOrderNo());
        assertEquals(ZoneOffset.ofHours(8), result.getFinishTime().getOffset());
    }

    @Test
    void appStrategiesUseNetpayApp() {
        var product = ProductEnum.UMS_APP;
        assertEquals(product, new UmsAppPayStrategy(null, null).getProduct());
        assertEquals(product, new UmsAppSyncStrategy(null, null).getProduct());
        assertEquals(product, new UmsAppCloseStrategy(null, null).getProduct());
        assertEquals(product, new UmsAppRefundStrategy(null, null).getProduct());
        assertEquals(product, new UmsAppSyncRefundStrategy(null, null).getProduct());
        assertEquals(UmsPayMethod.WECHAT_APP, UmsStrategySupport.resolveCloseSyncMethod(product));
    }

    @Test
    void barcodeStrategiesUsePosLink() {
        var product = ProductEnum.UMS_BARCODE;
        assertEquals(product, new UmsBarcodePayStrategy(null, null).getProduct());
        assertEquals(product, new UmsBarcodeSyncStrategy(null, null).getProduct());
        assertEquals(product, new UmsBarcodeCloseStrategy(null, null).getProduct());
        assertEquals(product, new UmsBarcodeRefundStrategy(null, null).getProduct());
        assertEquals(product, new UmsBarcodeSyncRefundStrategy(null, null).getProduct());
        assertEquals(UmsPayMethod.BARCODE, UmsStrategySupport.resolveCloseSyncMethod(product));
        assertEquals(UmsPayMethod.QRCODE, UmsStrategySupport.resolveCloseSyncMethod(ProductEnum.UMS_QRCODE));
        assertEquals(UmsPayMethod.ALIPAY_H5, UmsStrategySupport.resolveCloseSyncMethod(ProductEnum.UMS_H5));
    }
}
