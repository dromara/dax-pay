package cn.daxpay.open.plugin.ai.tool;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;

import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AiToolCallRecorderTest {

    @Test
    void recordsBothOutcomesWithoutChangingToolResults() {
        var events = new ArrayList<Object>();
        var collector = new AiToolCallCollector(events::add);
        var context = new ToolContext(Map.of(AiToolCallRecorder.COLLECTOR_KEY, collector));
        assertEquals("ok", AiToolCallRecorder.wrap(context, "read", () -> "ok"));
        var failure = new IllegalStateException("failed");
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> AiToolCallRecorder.wrap(context, "write", () -> { throw failure; })));
        assertEquals(4, events.size());
        var summaries = collector.getSummaries();
        assertEquals(2, summaries.size());
        assertTrue(summaries.getFirst().success());
        assertFalse(summaries.getLast().success());
        assertEquals("failed", summaries.getLast().error());
        assertEquals("ok", AiToolCallRecorder.wrap(null, "read", () -> "ok"));
    }
}
