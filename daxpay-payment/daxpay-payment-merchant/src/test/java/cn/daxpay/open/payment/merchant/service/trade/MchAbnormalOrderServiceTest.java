package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.abnormal.service.AbnormalOrderService;
import cn.daxpay.open.payment.trade.abnormal.param.AbnormalOrderQuery;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 商户端异常订单服务单测
///
/// 覆盖商户自助处置的归属校验:
/// - 跨商户(非本商户)异常单按不存在拒绝, 不触达核心处置
/// - 本商户异常单可确认成功/忽略, 操作人取当前登录账号
@ExtendWith(MockitoExtension.class)
class MchAbnormalOrderServiceTest {

    private static final String MCH_NO = "M100";

    @Mock
    private PaymentContext paymentContext;

    @Mock
    private AbnormalOrderManager abnormalOrderManager;

    @Mock
    private AbnormalOrderService abnormalOrderService;

    @Mock
    private MchPayCallbackRecordService callbackRecordService;

    private MchAbnormalOrderService service;

    private MockedStatic<SecurityUtil> securityUtilMock;

    @BeforeEach
    void setUp() {
        service = new MchAbnormalOrderService(paymentContext, abnormalOrderManager, abnormalOrderService,
                callbackRecordService);
        securityUtilMock = mockStatic(SecurityUtil.class);
        when(paymentContext.getMchNo()).thenReturn(MCH_NO);
    }

    @AfterEach
    void tearDown() {
        securityUtilMock.close();
    }

    @Test
    @DisplayName("跨商户确认成功: 按不存在拒绝且不触达核心处置")
    void confirmSuccessAcrossMerchantShouldBeRejected() {
        when(abnormalOrderManager.findByIdAndMchNo(1L, MCH_NO)).thenReturn(Optional.empty());

        assertThrows(DataNotExistException.class, () -> service.confirmSuccess(1L, "已核实"));
        verifyNoInteractions(abnormalOrderService);
    }

    @Test
    @DisplayName("本商户确认成功: 携带商户号与当前操作人委托核心处置")
    void confirmSuccessOwnedShouldDelegateWithMchNo() {
        this.mockUser();
        when(abnormalOrderManager.findByIdAndMchNo(1L, MCH_NO))
                .thenReturn(Optional.of(this.abnormalOrder()));

        service.confirmSuccess(1L, "已核实");

        verify(abnormalOrderService).confirmSuccess(1L, MCH_NO, "mchAdmin", "已核实");
    }

    @Test
    @DisplayName("跨商户忽略: 按不存在拒绝且不触达核心处置")
    void ignoreAcrossMerchantShouldBeRejected() {
        when(abnormalOrderManager.findByIdAndMchNo(1L, MCH_NO)).thenReturn(Optional.empty());

        assertThrows(DataNotExistException.class, () -> service.ignore(1L, "无需入账"));
        verifyNoInteractions(abnormalOrderService);
    }

    @Test
    @DisplayName("本商户忽略: 携带商户号与当前操作人委托核心处置")
    void ignoreOwnedShouldDelegateWithMchNo() {
        this.mockUser();
        when(abnormalOrderManager.findByIdAndMchNo(1L, MCH_NO))
                .thenReturn(Optional.of(this.abnormalOrder()));

        service.ignore(1L, "无需入账");

        verify(abnormalOrderService).ignore(1L, MCH_NO, "mchAdmin", "无需入账");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void pageAndDetailShouldApplyCallbackPermissionToSnapshot(boolean viewable) {
        var order = abnormalOrder();
        order.setCallbackNotifyInfo("snapshot");
        var pageParam = new PageParam();
        var query = new AbnormalOrderQuery();
        query.setMchNo("other");
        var page = new Page<AbnormalOrder>();
        page.setRecords(List.of(order));
        when(abnormalOrderManager.page(pageParam, query)).thenReturn(page);
        when(abnormalOrderManager.findByIdAndMchNo(1L, MCH_NO)).thenReturn(Optional.of(order));
        when(callbackRecordService.hasNotifyPermission()).thenReturn(viewable);

        var row = service.page(pageParam, query).getRecords().getFirst();
        assertEquals(MCH_NO, query.getMchNo());
        for (var result : List.of(row, service.findById(1L))) {
            assertEquals(Boolean.valueOf(viewable), result.getCallbackNotifyViewable());
            assertEquals(viewable ? "snapshot" : null, result.getCallbackNotifyInfo());
        }
    }

    @Test
    void detailAcrossMerchantShouldBeRejected() {
        when(abnormalOrderManager.findByIdAndMchNo(1L, MCH_NO)).thenReturn(Optional.empty());
        assertThrows(DataNotExistException.class, () -> service.findById(1L));
        verifyNoInteractions(callbackRecordService);
    }

    /// 构造当前登录商户操作员
    private void mockUser() {
        UserDetail user = new UserDetail()
                .setId(1L)
                .setAccount("mchAdmin");
        securityUtilMock.when(SecurityUtil::getCurrentUser).thenReturn(Optional.of(user));
    }

    /// 构造归属当前商户的异常单
    private AbnormalOrder abnormalOrder() {
        AbnormalOrder abnormal = new AbnormalOrder();
        abnormal.setId(1L);
        abnormal.setMchNo(MCH_NO);
        return abnormal;
    }
}
