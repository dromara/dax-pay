package cn.daxpay.open.channel.alipay.strategy.complaint;

import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/// # 支付宝投诉完结参数校验单测
///
/// 覆盖 RiskGO 结果码规则:
/// - 结果码必填, 不能沿用固定值「已退款」;
/// - 结果码必须在六种处理结果之内;
/// - 除「已退款/已提交证明」外必须填写处理说明;
/// - 非支付宝平台不校验。
class AlipayComplaintStrategyTest {

    private AlipayComplaintStrategy strategy;

    @BeforeEach
    void setUp() {
        // 校验逻辑不依赖通道调用与凭证组装, 仅实例化策略
        strategy = new AlipayComplaintStrategy(null, null, null);
    }

    @Test
    @DisplayName("完结校验: 结果码为空时拒绝")
    void validateFinishRejectsBlankResultCode() {
        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> strategy.validateFinish(ComplaintPlatformEnum.ALIPAY, null, null));

        assertEquals("pay.error.complaint.finishResultRequired", exception.resolveMessageKey(),
                "支付宝完结必须选择处理结果");
    }

    @Test
    @DisplayName("完结校验: 非法结果码时拒绝")
    void validateFinishRejectsUnknownResultCode() {
        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> strategy.validateFinish(ComplaintPlatformEnum.ALIPAY, "UNKNOWN_CODE", "说明"));

        assertEquals("pay.error.complaint.finishResultInvalid", exception.resolveMessageKey(),
                "结果码必须在六种处理结果之内");
    }

    @Test
    @DisplayName("完结校验: 部分结果码必须填写处理说明")
    void validateFinishRequiresContentForSomeCodes() {
        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> strategy.validateFinish(ComplaintPlatformEnum.ALIPAY, "ORTHER", " "));

        assertEquals("pay.error.complaint.finishContentRequired", exception.resolveMessageKey(),
                "ORTHER 结果码必须填写说明");
    }

    @Test
    @DisplayName("完结校验: 已退款/已提交证明允许不填说明")
    void validateFinishAllowsNoContentForRefundAndProof() {
        assertDoesNotThrow(() -> strategy.validateFinish(ComplaintPlatformEnum.ALIPAY, "REFUND", null),
                "已退款无需说明");
        assertDoesNotThrow(() -> strategy.validateFinish(ComplaintPlatformEnum.ALIPAY, "SUBMIT_PROOF_NOT_CONTACTED", null),
                "已提交证明无需说明");
    }

    @Test
    @DisplayName("完结校验: 其他结果码填写说明后通过")
    void validateFinishPassesWithContent() {
        assertDoesNotThrow(() -> strategy.validateFinish(ComplaintPlatformEnum.ALIPAY,
                "CONSENSUS_WITH_CLIENT", "已与用户达成一致"), "填写说明后应通过校验");
    }

    @Test
    @DisplayName("完结校验: 非支付宝平台不校验")
    void validateFinishSkipsOtherPlatforms() {
        assertDoesNotThrow(() -> strategy.validateFinish(ComplaintPlatformEnum.WECHAT, null, null),
                "非支付宝平台不使用 RiskGO 结果码");
    }
}
