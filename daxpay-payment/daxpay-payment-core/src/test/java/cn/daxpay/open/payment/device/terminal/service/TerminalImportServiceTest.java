package cn.daxpay.open.payment.device.terminal.service;

import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.device.terminal.bo.TerminalPullQuery;
import cn.daxpay.open.payment.device.terminal.bo.TerminalSnapshot;
import cn.daxpay.open.payment.device.terminal.bo.TerminalSnapshotPage;
import cn.daxpay.open.payment.device.terminal.dao.ChannelTerminalManager;
import cn.daxpay.open.payment.device.terminal.entity.DeviceChannelTerminal;
import cn.daxpay.open.payment.device.terminal.param.ChannelTerminalSaveParam;
import cn.daxpay.open.payment.device.terminal.param.TerminalImportParam;
import cn.daxpay.open.payment.device.terminal.strategy.AbsChannelTerminalStrategy;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TerminalImportServiceTest {

    private final ChannelMerchantManager merchants = mock(ChannelMerchantManager.class);
    private final ChannelTerminalManager terminals = mock(ChannelTerminalManager.class);
    private final ChannelTerminalManageSupport manage = mock(ChannelTerminalManageSupport.class);
    private final TerminalImportService service = new TerminalImportService(merchants, terminals, manage);
    private final TerminalImportParam param = new TerminalImportParam().setChannelMchNo("C")
            .setType("wechat").setFeeType("01");
    private final ChannelMerchant merchant = new ChannelMerchant().setChannelMchNo("C").setProduct("ada_pay");

    private TerminalSnapshot row(String owner, String device) {
        return new TerminalSnapshot(device, "SN", "T", "wechat", "01", "02", "model", owner, "bound");
    }

    @Test
    void protectsMerchantAndRejectsIncompleteOrMixedPages() {
        merchant.setMchNo("M");
        when(merchants.findByChannelMchNo("C")).thenReturn(Optional.of(merchant));
        assertThrows(DataNotExistException.class, () -> service.preview(param, "OTHER"));
        verifyNoInteractions(terminals, manage);
        var row = row("M1", "D1");
        for (var items : List.of(List.of(row), List.of(row, row), List.of(row, row("OTHER", "D2")))) {
            assertThrows(BizInfoException.class, () -> TerminalSnapshotPage.collect(null, "wechat", "01", null,
                    10, page -> new DaxResult<>(0, new TerminalSnapshotPage(2L, items), "ok")));
        }
    }

    @Test
    void rechecksSignedMerchantAndDeviceAndDoesNotImportDuringPreview() {
        merchant.setMchNo("M");
        when(merchants.findByChannelMchNo("C")).thenReturn(Optional.of(merchant));
        var strategy = mock(AbsChannelTerminalStrategy.class);
        when(strategy.supportsImport()).thenReturn(true);
        var row = row("M1", "D1");
        when(strategy.pull("M", "C", new TerminalPullQuery(null, "wechat", "01", null)))
                .thenReturn(List.of(row, row("M1", "D2")));
        when(terminals.listReported("M", "C")).thenReturn(List.of(new DeviceChannelTerminal().setOutTerminalNo("D2")));
        var mapper = new ObjectMapper();
        try (var factory = mockStatic(PaymentStrategyFactory.class); var json = mockStatic(JacksonUtil.class)) {
            factory.when(() -> PaymentStrategyFactory.findOptionallyByProduct("ada_pay", AbsChannelTerminalStrategy.class))
                    .thenReturn(Optional.of(strategy));
            json.when(() -> JacksonUtil.toJson(any())).thenAnswer(call -> mapper.writeValueAsString(call.getArgument(0)));
            var preview = service.preview(param, "M");
            assertTrue(preview.getLast().duplicate());
            verifyNoInteractions(manage);
            param.setImportVersion(preview.getFirst().importVersion()).setOutTerminalNo("D1").setSystemTerminalNo("S1");
            var query = new TerminalPullQuery(null, "wechat", "01", "D1");
            when(strategy.pull("M", "C", query)).thenReturn(List.of(row("M2", "D1"))).thenReturn(List.of(row));
            assertThrows(BizInfoException.class, () -> service.confirm(param, "M"));
            verifyNoInteractions(manage);
            service.confirm(param, "M");
            var saved = ArgumentCaptor.forClass(ChannelTerminalSaveParam.class);
            verify(manage).addImported(saved.capture(), eq(merchant), eq("D1"));
            assertEquals("S1", saved.getValue().getSystemTerminalNo());
            assertEquals("wechat", saved.getValue().getType());
            assertTrue(saved.getValue().getExtra().contains("fee_type"));
        }
    }
}
