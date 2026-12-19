package cn.daxpay.open.payment.trade.alloc.result.export;

import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AllocOrderExportResultTest {

    @Test
    void exportUsesCurrencyAndTimeZoneAndKeepsHistoricalCodes() {
        var row = new AllocOrderResult().setAmount(1234L).setCurrency("cny")
                .setStatus("legacy").setProduct("old_channel").setAllocType("legacy_type");
        row.setCreateTime(OffsetDateTime.parse("2026-01-01T20:00:00Z"));
        var exported = AllocOrderExportResult.from(row);
        assertEquals("12.34", exported.getAmount());
        assertEquals("legacy", exported.getStatus());
        assertEquals("old_channel", exported.getProduct());
        assertEquals("legacy_type", exported.getAllocType());
        assertTrue(exported.getCreateTime().contains("2026-01-02"));
        assertEquals("1234", AllocOrderExportResult.from(row.setCurrency("jpy")).getAmount());
    }
}
