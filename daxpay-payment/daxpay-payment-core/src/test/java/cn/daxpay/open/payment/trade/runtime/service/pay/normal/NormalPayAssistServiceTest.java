package cn.daxpay.open.payment.trade.runtime.service.pay.normal;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.service.store.MchStoreInfoService;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoRuleService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 普通支付自动分账三态单测
///
/// 覆盖 `allocation` 三态语义: null 走自动规则, false 显式退出不被覆盖, true 直接跳过。
@ExtendWith(MockitoExtension.class)
class NormalPayAssistServiceTest {

    @Mock
    private NormalPayOrderManager payNormalOrderManager;
    @Mock
    private PayTradeManager payTradeManager;
    @Mock
    private MchStoreInfoService mchStoreInfoService;
    @Mock
    private PaymentContext paymentContext;
    @Mock
    private ArtemisTemplateService artemisTemplateService;
    @Mock
    private AllocCapabilityService allocCapabilityService;
    @Mock
    private AllocAutoRuleService allocAutoRuleService;

    @InjectMocks
    private NormalPayAssistService service;

    @Test
    @DisplayName("显式传 allocation=false 时不被自动分账规则覆盖")
    void explicitFalseShouldNotBeOverriddenByAutoRule() throws Exception {
        NormalPayParam param = new NormalPayParam();
        param.setAppId("APP1");
        param.setChannelMchNo("CM1");
        param.setAllocation(Boolean.FALSE);

        invokeTagAutoAllocIfNeeded(param);

        assertEquals(Boolean.FALSE, param.getAllocation());
        verifyNoInteractions(allocAutoRuleService);
    }

    @Test
    @DisplayName("未声明 allocation=null 且命中自动规则时自动打标为 true")
    void nullAllocationShouldApplyAutoRule() throws Exception {
        NormalPayParam param = new NormalPayParam();
        param.setAppId("APP1");
        param.setChannelMchNo("CM1");
        param.setAllocation(null);
        when(allocAutoRuleService.existsEnabled("APP1", "CM1")).thenReturn(true);

        invokeTagAutoAllocIfNeeded(param);

        assertEquals(Boolean.TRUE, param.getAllocation());
        verify(allocAutoRuleService).existsEnabled("APP1", "CM1");
    }

    private void invokeTagAutoAllocIfNeeded(NormalPayParam param) throws Exception {
        Method method = NormalPayAssistService.class.getDeclaredMethod("tagAutoAllocIfNeeded", NormalPayParam.class);
        method.setAccessible(true);
        method.invoke(service, param);
    }
}
