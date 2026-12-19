package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.record.service.TradeBizLocator;
import cn.daxpay.open.payment.trade.record.dao.PayCallbackRecordManager;
import cn.daxpay.open.payment.trade.record.entity.PayCallbackRecord;
import cn.daxpay.open.payment.trade.record.result.PayCallbackRecordResult;
import cn.daxpay.open.payment.trade.record.param.PayCallbackRecordQuery;
import cn.daxpay.open.platform.capability.auth.exception.RouterCheckException;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.iam.service.upms.UserRolePremService;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/// # 商户端回调记录服务单测
///
/// 覆盖报文权限口径(反转 07-25 商户端不下发原始报文):
/// - 无 notify 权限: 详情 notifyViewable=false 且报文不下发; /notify 调用被拒
/// - 有 notify 权限: 详情 notifyViewable=true 且报文仍不下发; /notify 返回报文原文
@ExtendWith(MockitoExtension.class)
class MchPayCallbackRecordServiceTest {

    private static final String MCH_NO = "M100";
    private static final String NOTIFY_JSON = "{\"trade_no\":\"T100\"}";
    private static final String NOTIFY_PERM_CODE = "trade:callback-record:notify";

    @Mock
    private PaymentContext paymentContext;

    @Mock
    private PayCallbackRecordManager callbackRecordManager;

    @Mock
    private TransService transService;

    @Mock
    private UserRolePremService userRolePremService;

    @Mock
    private TradeBizLocator tradeBizLocator;

    private MchPayCallbackRecordService service;

    private MockedStatic<SecurityUtil> securityUtilMock;

    @BeforeEach
    void setUp() {
        service = new MchPayCallbackRecordService(paymentContext, callbackRecordManager, transService,
                tradeBizLocator, userRolePremService);
        securityUtilMock = mockStatic(SecurityUtil.class);
        when(paymentContext.getMchNo()).thenReturn(MCH_NO);
    }

    @AfterEach
    void tearDown() {
        securityUtilMock.close();
    }

    @Test
    @DisplayName("无报文权限: 详情 notifyViewable=false 且报文不下发")
    void findByIdWithoutNotifyPermissionShouldHideNotify() {
        this.mockUser();
        when(userRolePremService.findAllCodesByUser(1L)).thenReturn(List.of("trade:callback-record:view"));
        when(callbackRecordManager.findByIdAndMchNo(9L, MCH_NO)).thenReturn(Optional.of(this.record()));

        PayCallbackRecordResult result = service.findById(9L);

        assertFalse(result.getNotifyViewable());
        assertNull(result.getNotifyInfo());
        assertNull(result.getMchNo());
    }

    @Test
    @DisplayName("有报文权限: 详情 notifyViewable=true 且报文仍不下发")
    void findByIdWithNotifyPermissionShouldOnlyFlagViewable() {
        this.mockUser();
        when(userRolePremService.findAllCodesByUser(1L)).thenReturn(List.of(NOTIFY_PERM_CODE));
        when(callbackRecordManager.findByIdAndMchNo(9L, MCH_NO)).thenReturn(Optional.of(this.record()));

        PayCallbackRecordResult result = service.findById(9L);

        assertTrue(result.getNotifyViewable());
        assertNull(result.getNotifyInfo());
    }

    @Test
    @DisplayName("无报文权限: /notify 调用被拒且不触达记录")
    void getNotifyInfoWithoutPermissionShouldThrow() {
        this.mockUser();
        when(userRolePremService.findAllCodesByUser(1L)).thenReturn(List.of("trade:callback-record:view"));

        assertThrows(RouterCheckException.class, () -> service.getNotifyInfo(9L));
        verifyNoInteractions(callbackRecordManager);
    }

    @Test
    @DisplayName("有报文权限: /notify 返回报文原文")
    void getNotifyInfoWithPermissionShouldReturnPayload() {
        this.mockUser();
        when(userRolePremService.findAllCodesByUser(1L)).thenReturn(List.of(NOTIFY_PERM_CODE));
        when(callbackRecordManager.findByIdAndMchNo(9L, MCH_NO)).thenReturn(Optional.of(this.record()));

        assertEquals(NOTIFY_JSON, service.getNotifyInfo(9L));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void pageShouldOnlyReturnPermissionFlag(boolean viewable) {
        mockUser();
        when(userRolePremService.findAllCodesByUser(1L)).thenReturn(viewable ? List.of(NOTIFY_PERM_CODE) : List.of());
        var pageParam = new PageParam();
        var query = new PayCallbackRecordQuery();
        query.setMchNo("other");
        var page = new Page<PayCallbackRecord>();
        page.setRecords(List.of(record(), record()));
        when(callbackRecordManager.page(pageParam, query)).thenReturn(page);

        var rows = service.page(pageParam, query).getRecords();
        assertEquals(MCH_NO, query.getMchNo());
        assertEquals(2, rows.size());
        for (var row : rows) {
            assertEquals(Boolean.valueOf(viewable), row.getNotifyViewable());
            assertNull(row.getNotifyInfo());
        }
    }

    @Test
    void notifyAcrossMerchantShouldBeRejected() {
        mockUser();
        when(userRolePremService.findAllCodesByUser(1L)).thenReturn(List.of(NOTIFY_PERM_CODE));
        when(callbackRecordManager.findByIdAndMchNo(9L, MCH_NO)).thenReturn(Optional.empty());
        assertThrows(DataNotExistException.class, () -> service.getNotifyInfo(9L));
    }

    /// 构造当前登录商户操作员
    private void mockUser() {
        UserDetail user = new UserDetail()
                .setId(1L)
                .setAccount("mchAdmin");
        securityUtilMock.when(SecurityUtil::getCurrentUser).thenReturn(Optional.of(user));
    }

    /// 构造回调记录(含原始报文)
    private PayCallbackRecord record() {
        PayCallbackRecord record = new PayCallbackRecord()
                .setNotifyInfo(NOTIFY_JSON)
                .setStatus(CallbackStatusEnum.SUCCESS.getCode());
        record.setId(9L);
        record.setMchNo(MCH_NO);
        return record;
    }
}
