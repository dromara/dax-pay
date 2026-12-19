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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 付款码族必填建单前拦截测试
///
/// 锁定 [NormalPayService#payHandle] 中付款码必填校验的位置: 通道路由解析之后、任何订单读写之前。
/// 覆盖:
/// 1. 跟路由模式(显式传付款码方式)缺付款码 → 建单前拦截, 订单支撑服务零交互;
/// 2. 直接指定模式(method 由路由按能力反推回填)缺付款码 → 回填后同样拦截。
/// 全程 Mockito 隔离, 不连库、不起 Spring; 未用到的构造依赖由 @InjectMocks 置空, 拦截点之前不触及。
@ExtendWith(MockitoExtension.class)
class NormalPayBarcodeAuthCodeTest {

    private static final String MCH_NO = "M1789005525459";

    private static final String APP_ID = "APP-001";

    /// 「付款码不能为空」文案 i18n key
    private static final String AUTH_CODE_REQUIRED_KEY = "pay.error.barcode.required";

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
        when(merchantContextLoader.resolveApp(MCH_NO, APP_ID))
                .thenReturn(new MchAppInfoAccessInfo().setAppId(APP_ID));
        // 幂等重入快照预读: 无原单 → snapshot 为 null, 路由按首次下单口径解析
        when(normalPayOrderManager.findByBizOrderNoAndMch(anyString(), anyString())).thenReturn(Optional.empty());
        param = new NormalPayParam();
        param.setMchNo(MCH_NO);
        param.setAppId(APP_ID);
        param.setBizOrderNo("BAR-REQUIRED-001");
        param.setTitle("付款码必填校验");
        param.setAmount(101L);
    }

    @Test
    @DisplayName("显式付款码方式缺付款码: 建单前拦截且不触碰订单支撑服务")
    void payHandle_barcodeWithoutAuthCode_shouldRejectBeforeOrder() {
        param.setMethod(PayMethodEnum.WECHAT_BARCODE.getCode());

        BizInfoException ex = assertThrows(BizInfoException.class,
                () -> service.payHandle(param, PayEntryInput.EMPTY));

        assertEquals(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, ex.getCode());
        assertEquals(AUTH_CODE_REQUIRED_KEY, ex.getMessage());
        // 未查单、未建单: 拦截点位于任何订单读写之前
        verifyNoInteractions(payAssistService);
    }

    @Test
    @DisplayName("直接指定缺付款码: method 经路由回填后同样拦截")
    void payHandle_directAssignWithoutAuthCode_shouldRejectAfterRouteBackfill() {
        // 直接指定模式 method 可空, 由路由按能力反推回填; 模拟回填为微信付款码方式
        // 双参重载: 首次下单无原单快照, 第二个实参恒为 null
        doAnswer(invocation -> {
            NormalPayParam routingParam = invocation.getArgument(0);
            routingParam.setMethod(PayMethodEnum.WECHAT_BARCODE.getCode());
            return null;
        }).when(payRouteService).resolve(same(param), isNull());

        BizInfoException ex = assertThrows(BizInfoException.class,
                () -> service.payHandle(param, PayEntryInput.EMPTY));

        assertEquals(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, ex.getCode());
        assertEquals(AUTH_CODE_REQUIRED_KEY, ex.getMessage());
        verifyNoInteractions(payAssistService);
    }
}
