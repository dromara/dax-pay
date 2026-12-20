package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintFinishResultParam;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintTodoSummaryResult;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintService;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 商户端投诉服务单测
///
/// 覆盖商户自助处理入口的归属校验与带结果码完结转发:
/// - 跨商户投诉单按不存在拒绝, 不触达领域服务;
/// - 本商户投诉单可带结果码/说明完结;
/// - 待办汇总直接委托领域服务(租户由 TenantLine 与领域层双重保证)。
@ExtendWith(MockitoExtension.class)
class MchComplaintServiceTest {

    private static final String MCH_NO = "M100";

    private static final Long COMPLAINT_ID = 9L;

    @Mock
    private ComplaintService complaintService;

    @Mock
    private PaymentContext paymentContext;

    private MchComplaintService service;

    @BeforeEach
    void setUp() {
        service = new MchComplaintService(complaintService, paymentContext);
        // 待办汇总不读商户号, 用 lenient 避免严格桩校验误报
        lenient().when(paymentContext.getMchNo()).thenReturn(MCH_NO);
    }

    @Test
    @DisplayName("跨商户完结: 按不存在拒绝且不触达领域服务")
    void finishWithResultAcrossMerchantShouldBeRejected() {
        PayComplaint other = new PayComplaint().setStatus("pending");
        other.setId(COMPLAINT_ID);
        other.setMchNo("M-OTHER");
        when(complaintService.findByIdEntity(COMPLAINT_ID)).thenReturn(other);

        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> service.finishWithResult(new ComplaintFinishResultParam()
                        .setId(COMPLAINT_ID).setResultCode("ORTHER").setContent("已处理")));

        assertEquals("pay.error.complaint.notFound", exception.resolveMessageKey(),
                "跨商户访问按不存在处理");
        verify(complaintService, never()).finish(COMPLAINT_ID, "ORTHER", "已处理");
    }

    @Test
    @DisplayName("本商户完结: 结果码与说明原样转发领域服务")
    void finishWithResultOwnedShouldDelegate() {
        PayComplaint owned = new PayComplaint().setStatus("processing");
        owned.setId(COMPLAINT_ID);
        owned.setMchNo(MCH_NO);
        when(complaintService.findByIdEntity(COMPLAINT_ID)).thenReturn(owned);

        service.finishWithResult(new ComplaintFinishResultParam()
                .setId(COMPLAINT_ID).setResultCode("CONSENSUS_WITH_CLIENT").setContent("已与用户达成一致"));

        verify(complaintService).finish(COMPLAINT_ID, "CONSENSUS_WITH_CLIENT", "已与用户达成一致");
    }

    @Test
    @DisplayName("待办汇总: 直接委托领域服务")
    void todoSummaryShouldDelegate() {
        ComplaintTodoSummaryResult summary = new ComplaintTodoSummaryResult().setPendingCount(5L);
        when(complaintService.todoSummary()).thenReturn(summary);

        ComplaintTodoSummaryResult result = service.todoSummary();

        assertSame(summary, result, "待办汇总须原样透出领域服务结果");
        verify(complaintService).todoSummary();
    }
}
