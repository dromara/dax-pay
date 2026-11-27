package cn.daxpay.open.payment.trade.util;

import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.platform.core.enums.pay.pay.PayStatusEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// # 对外支付状态归一滴单测
///
/// 覆盖四段判定优先级: 已收款 > 容器过期 > 资金态 > 容器态, 以及未知/空值兜底。
class UnipayPayStatusMapperTest {

    private static final String NORMAL = PayTradeTypeEnum.NORMAL.getCode();

    private static final String GATEWAY = PayTradeTypeEnum.GATEWAY.getCode();

    @Test
    @DisplayName("资金态映射: init→wait / processing→progress / success→success / fail→fail")
    void fromFundStatus() {
        assertEquals(PayStatusEnum.WAIT.getCode(),
                UnipayPayStatusMapper.resolve(PayFundStatusEnum.INIT.getCode(), NORMAL,
                        NormalPayOrderStatusEnum.WAIT_PAY.getCode()));
        assertEquals(PayStatusEnum.PROGRESS.getCode(),
                UnipayPayStatusMapper.resolve(PayFundStatusEnum.PROCESSING.getCode(), NORMAL,
                        NormalPayOrderStatusEnum.WAIT_PAY.getCode()));
        assertEquals(PayStatusEnum.SUCCESS.getCode(),
                UnipayPayStatusMapper.resolve(PayFundStatusEnum.SUCCESS.getCode(), NORMAL,
                        NormalPayOrderStatusEnum.PAID.getCode()));
        assertEquals(PayStatusEnum.FAIL.getCode(),
                UnipayPayStatusMapper.resolve(PayFundStatusEnum.FAIL.getCode(), NORMAL,
                        NormalPayOrderStatusEnum.FAILED.getCode()));
    }

    @Test
    @DisplayName("无资金态(网关预下单未支付): 走容器态, 不返回 null")
    void fromGatewayContainerStatus() {
        assertEquals(PayStatusEnum.WAIT.getCode(),
                UnipayPayStatusMapper.resolve(null, GATEWAY,
                        GatewayOrderStatusEnum.WAIT_PAY.getCode()));
        assertEquals(PayStatusEnum.PROGRESS.getCode(),
                UnipayPayStatusMapper.resolve(null, GATEWAY,
                        GatewayOrderStatusEnum.PAYING.getCode()));
        assertEquals(PayStatusEnum.SUCCESS.getCode(),
                UnipayPayStatusMapper.resolve(null, GATEWAY,
                        GatewayOrderStatusEnum.PAID.getCode()));
    }

    @Test
    @DisplayName("容器过期优先判超时; 已收款优先于过期")
    void timeoutAndSuccessPriority() {
        assertEquals(PayStatusEnum.TIMEOUT.getCode(),
                UnipayPayStatusMapper.resolve(PayFundStatusEnum.CLOSE.getCode(), NORMAL,
                        NormalPayOrderStatusEnum.EXPIRED.getCode()));
        assertEquals(PayStatusEnum.TIMEOUT.getCode(),
                UnipayPayStatusMapper.resolve(null, GATEWAY,
                        GatewayOrderStatusEnum.EXPIRED.getCode()));
        // 过期后补付成功: 资金结果优先
        assertEquals(PayStatusEnum.SUCCESS.getCode(),
                UnipayPayStatusMapper.resolve(PayFundStatusEnum.SUCCESS.getCode(), NORMAL,
                        NormalPayOrderStatusEnum.EXPIRED.getCode()));
    }

    @Test
    @DisplayName("资金态 close/cancel 归一 close/cancel, 普通容器态 closed 归一 close")
    void closeAndCancel() {
        assertEquals(PayStatusEnum.CLOSE.getCode(),
                UnipayPayStatusMapper.resolve(PayFundStatusEnum.CLOSE.getCode(), NORMAL,
                        NormalPayOrderStatusEnum.WAIT_PAY.getCode()));
        assertEquals(PayStatusEnum.CANCEL.getCode(),
                UnipayPayStatusMapper.resolve(PayFundStatusEnum.CANCEL.getCode(), NORMAL,
                        NormalPayOrderStatusEnum.WAIT_PAY.getCode()));
        assertEquals(PayStatusEnum.CLOSE.getCode(),
                UnipayPayStatusMapper.resolve(null, NORMAL,
                        NormalPayOrderStatusEnum.CLOSED.getCode()));
    }

    @Test
    @DisplayName("未知/空值兜底为 wait, 保证对外只出现统一枚举")
    void blankFallback() {
        assertEquals(PayStatusEnum.WAIT.getCode(), UnipayPayStatusMapper.resolve(null, NORMAL, null));
        assertEquals(PayStatusEnum.WAIT.getCode(), UnipayPayStatusMapper.resolve(null, NORMAL, "unknown"));
    }
}
