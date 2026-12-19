package cn.daxpay.open.payment.trade.runtime.service.pay.normal;

import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.payment.common.access.MchAppInfoAccessInfo;
import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.route.service.runtime.PayRouteService;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.runtime.bo.PayEntryInput;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 付款码自动识别测试
///
/// 锁定 [NormalPayParam#getAutoBarcode] 与平台虚拟方式 `auto_barcode` 的识别语义:
/// 1. 微信/支付宝/银联前缀分别回填对应分钱包付款码方式;
/// 2. 与具体 method 互斥，支持指定 channelMchNo;
/// 3. 缺付款码时给出针对性提示(而非笼统的「支付方式不能为空」);
/// 4. 非付款码方式携带付款码直接拒绝(静默丢弃防护);
/// 5. autoBarcode 为空/false 时保持历史隐式识别行为。
/// payHandle 用例经路由 Mock 捕获 method 并中断后续链路, 锁定「识别先于路由」的顺序。
@ExtendWith(MockitoExtension.class)
class NormalPayAutoBarcodeTest {

    private static final String MCH_NO = "M1789005525459";

    private static final String APP_ID = "APP-001";

    /// 微信付款码: 10 开头 18 位
    private static final String WECHAT_CODE = "101234567890123456";

    /// 支付宝付款码: 28 开头 16 位
    private static final String ALIPAY_CODE = "2812345678901234";

    /// 银联付款码: 62 开头 19 位
    private static final String UNION_CODE = "6212345678901234567";

    @Mock
    private MerchantContextLoader merchantContextLoader;

    @Mock
    private PayRouteService payRouteService;

    @Mock
    private NormalPayAssistService payAssistService;

    @Mock
    private NormalPayOrderManager normalPayOrderManager;

    @InjectMocks
    private NormalPayService service;

    private NormalPayParam param;

    @BeforeEach
    void setUp() {
        param = new NormalPayParam();
        param.setMchNo(MCH_NO);
        param.setAppId(APP_ID);
        param.setBizOrderNo("AUTO-BARCODE-001");
        param.setTitle("付款码自动识别");
        param.setAmount(101L);
    }

    /// payHandle 链路的前置桩: 应用解析与幂等重入快照预读
    private void stubPayHandleDependencies() {
        when(merchantContextLoader.resolveApp(MCH_NO, APP_ID))
                .thenReturn(new MchAppInfoAccessInfo().setAppId(APP_ID));
        // 幂等重入快照预读: 无原单 → snapshot 为 null, 路由按首次下单口径解析
        when(normalPayOrderManager.findByBizOrderNoAndMch(anyString(), anyString())).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("autoBarcode=true: 三种前缀分别回填微信/支付宝/银联付款码方式")
    void autoBarcode_shouldResolveEachWallet() {
        param.setAutoBarcode(Boolean.TRUE);
        assertResolved(WECHAT_CODE, PayMethodEnum.WECHAT_BARCODE);
        assertResolved(ALIPAY_CODE, PayMethodEnum.ALIPAY_BARCODE);
        assertResolved(UNION_CODE, PayMethodEnum.UNION_BARCODE);
    }

    @Test
    @DisplayName("autoBarcode=true 与支付方式互斥: 同时指定直接拒绝")
    void autoBarcode_withMethod_shouldReject() {
        param.setAutoBarcode(Boolean.TRUE);
        param.setMethod(PayMethodEnum.WECHAT_BARCODE.getCode());
        param.setAuthCode(WECHAT_CODE);

        assertMessage("pay.error.barcode.autoMethodConflict");
    }

    @Test
    @DisplayName("autoBarcode=true 带通道商户号时补齐付款码能力")
    void autoBarcode_withChannelMchNo_shouldResolveCapability() {
        param.setAutoBarcode(Boolean.TRUE);
        param.setChannelMchNo("MOCKM99999");
        param.setAuthCode(WECHAT_CODE);

        service.resolveBarcodeMethodIfNeeded(param);
        assertEquals(PayMethodEnum.WECHAT_BARCODE.getCode(), param.getMethod());
        assertEquals(param.getMethod(), param.getCapability());
    }

    @Test
    void autoBarcode_shouldPreserveExplicitCapabilityForValidation() {
        param.setMethod(PayMethodEnum.AUTO_BARCODE.getCode());
        param.setChannelMchNo("MOCKM99999");
        param.setCapability(PayMethodEnum.ALIPAY_BARCODE.getCode());
        param.setAuthCode(WECHAT_CODE);
        service.resolveBarcodeMethodIfNeeded(param);
        assertEquals(PayMethodEnum.WECHAT_BARCODE.getCode(), param.getMethod());
        assertEquals(PayMethodEnum.ALIPAY_BARCODE.getCode(), param.getCapability());
    }

    @Test
    void implicitBarcode_shouldResolveDirectCapability() {
        param.setChannelMchNo("MOCKM99999");
        param.setAuthCode(ALIPAY_CODE);
        service.resolveBarcodeMethodIfNeeded(param);
        assertEquals(PayMethodEnum.ALIPAY_BARCODE.getCode(), param.getCapability());
    }

    @Test
    @DisplayName("autoBarcode=true 缺付款码: 提示付款码不能为空")
    void autoBarcode_withoutAuthCode_shouldReject() {
        param.setAutoBarcode(Boolean.TRUE);

        assertMessage("pay.error.barcode.autoAuthCodeRequired");
    }

    @Test
    @DisplayName("method=auto_barcode: 与 autoBarcode=true 等价, 按前缀回填")
    void autoBarcodeMethodCode_shouldResolve() {
        param.setMethod(PayMethodEnum.AUTO_BARCODE.getCode());
        param.setAuthCode(ALIPAY_CODE);

        service.resolveBarcodeMethodIfNeeded(param);

        assertEquals(PayMethodEnum.ALIPAY_BARCODE.getCode(), param.getMethod());
    }

    @Test
    @DisplayName("非付款码方式携带付款码: 拒绝而非静默丢弃")
    void nonBarcodeMethod_withAuthCode_shouldReject() {
        param.setMethod(PayMethodEnum.AGGREGATE_PAY_QRCODE.getCode());
        param.setAuthCode(WECHAT_CODE);

        assertMessage("pay.error.barcode.methodNotSupportBarcode");
    }

    @Test
    @DisplayName("autoBarcode 为空/false: method 留空 + 付款码仍按历史行为隐式识别")
    void implicitBarcode_shouldKeepBackfill() {
        param.setAutoBarcode(Boolean.FALSE);
        param.setAuthCode(WECHAT_CODE);
        service.resolveBarcodeMethodIfNeeded(param);
        assertEquals(PayMethodEnum.WECHAT_BARCODE.getCode(), param.getMethod());

        param.setMethod(null);
        param.setAutoBarcode(null);
        service.resolveBarcodeMethodIfNeeded(param);
        assertEquals(PayMethodEnum.WECHAT_BARCODE.getCode(), param.getMethod());
    }

    @Test
    @DisplayName("payHandle: autoBarcode=true 在通道路由前完成 method 覆盖")
    void payHandle_autoBarcode_shouldResolveBeforeRoute() {
        stubPayHandleDependencies();
        param.setAutoBarcode(Boolean.TRUE);
        param.setAuthCode(WECHAT_CODE);

        // 路由 Mock 捕获此刻的 method 后中断链路, 锁定识别发生在路由之前
        AtomicReference<String> routedMethod = new AtomicReference<>();
        doAnswer(invocation -> {
            routedMethod.set(param.getMethod());
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "test.routeReached");
        }).when(payRouteService).resolve(same(param), isNull());

        assertThrows(BizInfoException.class, () -> service.payHandle(param, PayEntryInput.EMPTY));

        assertEquals(PayMethodEnum.WECHAT_BARCODE.getCode(), routedMethod.get());
        // 未查单、未建单: 识别与拦截均早于订单读写
        verifyNoInteractions(payAssistService);
    }

    @Test
    @DisplayName("payHandle: autoBarcode=false 保留调用方显式 method")
    void payHandle_explicitBarcodeWithFalseFlag_shouldKeepMethod() {
        stubPayHandleDependencies();
        param.setAutoBarcode(Boolean.FALSE);
        param.setMethod(PayMethodEnum.UNION_BARCODE.getCode());
        param.setAuthCode(UNION_CODE);

        AtomicReference<String> routedMethod = new AtomicReference<>();
        doAnswer(invocation -> {
            routedMethod.set(param.getMethod());
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "test.routeReached");
        }).when(payRouteService).resolve(same(param), isNull());

        assertThrows(BizInfoException.class, () -> service.payHandle(param, PayEntryInput.EMPTY));

        assertEquals(PayMethodEnum.UNION_BARCODE.getCode(), routedMethod.get());
        verifyNoInteractions(payAssistService);
    }

    /// 断言按指定付款码识别回填为期望方式
    private void assertResolved(String authCode, PayMethodEnum expected) {
        param.setMethod(null);
        param.setAuthCode(authCode);
        service.resolveBarcodeMethodIfNeeded(param);
        assertEquals(expected.getCode(), param.getMethod());
    }

    /// 断言抛参数校验异常且 messageKey 匹配
    private void assertMessage(String expectedMessageKey) {
        BizInfoException ex = assertThrows(BizInfoException.class,
                () -> service.resolveBarcodeMethodIfNeeded(param));
        assertEquals(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, ex.getCode());
        assertEquals(expectedMessageKey, ex.getMessage());
    }
}
