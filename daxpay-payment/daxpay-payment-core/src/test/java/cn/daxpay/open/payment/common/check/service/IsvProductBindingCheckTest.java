package cn.daxpay.open.payment.common.check.service;

import cn.daxpay.open.payment.common.check.checker.IsvKeyBindingChecker;
import cn.daxpay.open.payment.common.check.checker.ProductBindingChecker;
import cn.daxpay.open.payment.common.check.model.ProductBindingCheckItem;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsvProductBindingCheckTest {

    @Test
    void defaultsToProductionAndReturnsOnlyCredentialStatus() {
        var checker = new IsvKeyBindingChecker(ProductEnum.HKRT_PAY, (product, sandbox) ->
                product.equals("hkrt_pay") && sandbox);
        var service = new ProductBindingCheckService(List.of(checker));
        var production = service.check("hkrt_pay");
        assertFalse(production.isAllConfigured());
        assertEquals(1, production.getTotalCount());
        assertEquals(0, production.getConfiguredCount());
        var sandbox = service.check("hkrt_pay", true);
        assertTrue(sandbox.isAllConfigured());
        assertEquals(1, sandbox.getConfiguredCount());
        var item = sandbox.getItems().getFirst();
        assertEquals("channelHealth.credentials", item.getTitleKey());
        assertEquals(item.getTitleKey(), item.getDescriptionKey());
        assertEquals("openKeyConfig", item.getAction());
        assertEquals("hkrt_pay.credentials", item.getItemKey());
        assertEquals(0, service.check("missing").getTotalCount());
    }

    @Test
    void singleEnvironmentCheckerRetainsOriginalBehavior() {
        var checker = new ProductBindingChecker() {
            @Override
            public String getProduct() {
                return "single";
            }

            @Override
            public List<ProductBindingCheckItem> check() {
                return List.of(new ProductBindingCheckItem().setConfigured(true));
            }
        };
        var service = new ProductBindingCheckService(List.of(checker));
        assertTrue(service.check("single").isAllConfigured());
        assertTrue(service.check("single", true).isAllConfigured());
    }
}
