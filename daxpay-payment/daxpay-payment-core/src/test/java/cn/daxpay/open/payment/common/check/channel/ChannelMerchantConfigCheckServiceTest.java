package cn.daxpay.open.payment.common.check.channel;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChannelMerchantConfigCheckServiceTest {

    @Test
    void mixedPagesGiveSameResultsAsIndividualChecksRegardlessOfOrder() {
        var checker = mock(ChannelMerchantConfigChecker.class);
        when(checker.getProducts()).thenReturn(Set.of("union_pay"));
        when(checker.batchCheck(anyList())).thenAnswer(invocation -> {
            List<ChannelMerchantRef> batch = invocation.getArgument(0);
            boolean sandbox = batch.getFirst().isSandbox();
            return batch.stream().collect(Collectors.toMap(ChannelMerchantRef::getId,
                    ref -> new ChannelMerchantConfigCheckResult().setConfigured(sandbox)));
        });
        var service = new ChannelMerchantConfigCheckService(List.of(checker));
        var live = new ChannelMerchantRef().setId(1L).setProduct("union_pay").setSandbox(false);
        var sandbox = new ChannelMerchantRef().setId(2L).setProduct("union_pay").setSandbox(true);
        for (var page : List.of(List.of(live, sandbox), List.of(sandbox, live))) {
            var results = service.batchCheckByRefs(page);
            assertFalse(results.get(1L).isConfigured());
            assertTrue(results.get(2L).isConfigured());
        }
        assertTrue(service.batchCheckByRefs(List.of(sandbox)).get(2L).isConfigured());
        assertFalse(service.batchCheckByRefs(List.of(live)).get(1L).isConfigured());
    }
}
