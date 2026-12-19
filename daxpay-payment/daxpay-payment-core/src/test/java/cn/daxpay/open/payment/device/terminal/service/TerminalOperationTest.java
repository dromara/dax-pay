package cn.daxpay.open.payment.device.terminal.service;

import cn.daxpay.open.payment.device.terminal.bo.TerminalOperateResult;
import cn.daxpay.open.payment.device.terminal.dao.ChannelTerminalManager;
import cn.daxpay.open.payment.device.terminal.dao.TerminalChannelBindManager;
import cn.daxpay.open.payment.device.terminal.entity.DeviceChannelTerminal;
import cn.daxpay.open.payment.device.terminal.entity.DeviceTerminalChannelBind;
import cn.daxpay.open.payment.device.terminal.param.ChannelTerminalRegisterParam;
import cn.daxpay.open.payment.device.terminal.param.ChannelTerminalReportParam;
import cn.daxpay.open.payment.device.terminal.strategy.AbsChannelTerminalStrategy;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TerminalOperationTest {

    private final ChannelTerminalManager terminals = mock(ChannelTerminalManager.class);
    private final TerminalChannelBindManager binds = mock(TerminalChannelBindManager.class);
    private final ChannelTerminalManageSupport manage = new ChannelTerminalManageSupport(
            terminals, binds, null, null, null, null, null, null);

    @Test
    void missingStrategyCannotBypassPendingBeforeAdminVerification() {
        var row = new DeviceChannelTerminal().setStatus("pending").setOutTerminalNo("D").setProduct("dougong_pay");
        row.setId(1L);
        when(terminals.findForUpdate(1L)).thenReturn(Optional.of(row));
        try (var factory = mockStatic(PaymentStrategyFactory.class)) {
            factory.when(() -> PaymentStrategyFactory.findOptionallyByProduct("dougong_pay", AbsChannelTerminalStrategy.class))
                    .thenReturn(Optional.empty());
            assertThrows(OperationFailException.class, () -> manage.cancel(1L, "更新设备"));
            assertEquals("pending", row.getStatus());
            verify(terminals, never()).updateById(row);

            // 运营人工核实后可订正，原有人工通道注销流程保持可用。
            manage.register(new ChannelTerminalRegisterParam().setId(1L).setStatus("submit"));
            assertEquals("submit", row.getStatus());
            manage.cancel(1L, null);
            assertEquals("logged", row.getStatus());
            assertEquals("D", row.getOutTerminalNo());
        }
    }

    @Test
    void cancelRequiresReasonAndTimeoutBlocksBlindRetryUntilSync() {
        var row = new DeviceChannelTerminal().setStatus("submit").setOutTerminalNo("D").setProduct("dougong_pay");
        row.setId(1L);
        when(terminals.findForUpdate(1L)).thenReturn(Optional.of(row));
        when(binds.findByChannelTerminalId(1L)).thenReturn(List.of(new DeviceTerminalChannelBind().setSystemTerminalNo("S")));
        var strategy = mock(AbsChannelTerminalStrategy.class);
        when(strategy.cancelReasonRequired()).thenReturn(true);
        try (var factory = mockStatic(PaymentStrategyFactory.class)) {
            factory.when(() -> PaymentStrategyFactory.findOptionallyByProduct("dougong_pay", AbsChannelTerminalStrategy.class))
                    .thenReturn(Optional.of(strategy));
            assertThrows(OperationFailException.class, () -> manage.cancel(1L, " "));
            verify(strategy, never()).cancel(any(), any(), any());
            when(strategy.cancel(row, "S", "更新设备")).thenThrow(new IllegalStateException("timeout"));
            manage.cancel(1L, "更新设备");
            assertEquals("pending", row.getStatus());
            assertEquals("D", row.getOutTerminalNo());
            assertThrows(OperationFailException.class, () -> manage.cancel(1L, "更新设备"));
            assertThrows(OperationFailException.class, () -> manage.report(new ChannelTerminalReportParam().setId(1L)));
            assertThrows(OperationFailException.class, () -> manage.delete(1L));
            assertThrows(OperationFailException.class, () -> manage.register(
                    new ChannelTerminalRegisterParam().setId(1L).setStatus("submit"), true));
            when(strategy.sync(row, "S")).thenReturn(TerminalOperateResult.success("submit", "D"));
            manage.sync(1L);
            assertEquals("submit", row.getStatus());
        }
    }
}
