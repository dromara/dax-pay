package cn.daxpay.open.channel.alipay.service.direct;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.channel.alipay.strategy.direct.pay.AlipayDirectPayStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlipayDirectConfigAssemblerTest {
    private final AlipayDirectAppManager apps = new AlipayDirectAppManager() {
        @Override
        public Optional<AlipayDirectApp> findByChannelMchNoAndAliAppId(String no, String id) {
            return "A".equals(id) ? Optional.of(app(id)) : Optional.empty();
        }
    };

    private final AlipayDirectAppCapabilityService bindings = new AlipayDirectAppCapabilityService(null, null, null) {
        @Override
        public Optional<AlipayDirectApp> resolveApp(String no, String capability) {
            return "C".equals(no) ? Optional.of(app("bound")) : Optional.empty();
        }
    };

    private final AlipayDirectConfigAssembler assembler = new AlipayDirectConfigAssembler(null, null, bindings, apps) {
        @Override
        AlipaySdkCredential assembleCredential(String no, AlipayDirectApp signer) {
            AlipaySdkCredential credential = new AlipaySdkCredential();
            credential.setAliAppId(signer.getAliAppId());
            credential.setMiniAppId(signer.getAliAppId());
            return credential;
        }
    };

    private static AlipayDirectApp app(String id) {
        var app = new AlipayDirectApp().setChannelMchNo("C").setAliAppId(id);
        app.setMchNo("M");
        return app;
    }

    private static NormalPayParam payment(String requested) {
        var param = new NormalPayParam();
        param.setMchNo("M");
        param.setChannelMchNo("C");
        param.setCapability("alipay_jsapi");
        param.setChannelAppId(requested);
        return param;
    }

    @Test
    void explicitBuyerAppDoesNotReplaceSigningSnapshot() {
        var param = payment("external");
        var context = new PayStrategyContext().setPayParam(param);
        new AlipayDirectPayStrategy(null, assembler).doBeforePay(context);
        var credential = context.getChannelConfig(AlipaySdkCredential.class);
        assertEquals("external", context.getSubAppId());
        assertEquals("external", credential.getMiniAppId());
        assertEquals("bound", credential.getAliAppId());
        assertEquals("bound", param.getChannelAppId());
    }

    @Test
    void retryRestoresBuyerWithoutChangingBlankRequest() {
        var ctx = new PayStrategyContext().setPayParam(payment(null));
        ctx.setRequestChannelAppId("");
        ctx.setChannelAppId("A");
        ctx.setSubAppId("external");
        new AlipayDirectPayStrategy(null, assembler).doBeforePay(ctx);
        assertEquals("", ctx.getRequestChannelAppId());
        assertEquals("A", ctx.getPayParam().getChannelAppId());
        assertEquals("external", ctx.getChannelConfig(AlipaySdkCredential.class).getMiniAppId());
    }

    @Test
    void existingSignerWinsEvenAfterRebinding() {
        var credential = assembler.buildNewPayConfig(payment("external"), "A");
        assertEquals("A", credential.getAliAppId());
        assertEquals("external", credential.getMiniAppId());
        assertEquals("A", assembler.buildNewPayConfig(payment("A"), null).getAliAppId());
        assertThrows(DataNotExistException.class, () -> assembler.buildNewPayConfig(payment("external"), "gone"));
        assertThrows(DataNotExistException.class, () -> assembler.buildConfig("M", "C", "alipay_jsapi", "gone"));
    }

    @Test
    void onlyLegacyMissingSignerFallsBackToBinding() {
        assertEquals("bound", assembler.buildReplayConfig("M", "C", "alipay_jsapi", null, true).getAliAppId());
        assertThrows(DataNotExistException.class, () -> assembler.buildReplayConfig("M", "C", "alipay_jsapi", null, false));
        assertThrows(DataNotExistException.class, () -> assembler.buildReplayConfig("M", "C", "alipay_jsapi", "gone", false));
    }

    @Test
    void cannotBypassBindingOrOwnership() {
        var param = payment("external");
        param.setChannelMchNo("other");
        assertThrows(BizInfoException.class, () -> assembler.buildNewPayConfig(param, null));
        assertThrows(DataNotExistException.class, () -> assembler.buildReplayConfig("other", "C", "alipay_jsapi", "A", false));
        assertThrows(DataNotExistException.class, () -> assembler.buildReplayConfig("M", "other", "alipay_jsapi", "A", false));
        var wrongOwner = payment("A");
        wrongOwner.setMchNo("other");
        assertThrows(DataNotExistException.class, () -> assembler.buildNewPayConfig(wrongOwner, null));
        var qr = payment("external");
        qr.setMethod("alipay_qr");
        assertThrows(DataNotExistException.class, () -> assembler.buildNewPayConfig(qr, null));
    }
}
