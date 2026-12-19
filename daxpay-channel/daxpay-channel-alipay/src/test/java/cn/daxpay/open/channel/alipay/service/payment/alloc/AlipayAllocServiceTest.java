package cn.daxpay.open.channel.alipay.service.payment.alloc;

import cn.daxpay.open.channel.alipay.client.AlipayChannelClient;
import cn.daxpay.open.channel.alipay.client.resp.AlipayAllocResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class AlipayAllocServiceTest {
    @Test
    void queryNeverReplacesChannelNumberWithRequestNumber() {
        var response = new AlipayAllocResp();
        response.setCode("10000").setSettleNo("A001");
        var service = service(response);
        assertNull(service.sync("A001", "P001", List.of(), null).getOutAllocNo());
        var finish = service.syncFinish("A001", "P001", null);
        assertNull(finish.getOutAllocNo());
        assertEquals("success", finish.getFinishState());
    }

    @Test
    void queryRequiresExplicitBusinessSuccess() {
        assertQueryFailed(new AlipayAllocResp().setCode("20000"), "20000");
        assertQueryFailed(new AlipayAllocResp().setCode("40004"), "40004");
        assertQueryFailed(new AlipayAllocResp().setCode("10000").setSubCode("ACQ.SYSTEM_ERROR"), "ACQ.SYSTEM_ERROR");
        assertQueryFailed(new AlipayAllocResp(), null);
        assertQueryFailed(null, null);
    }

    private void assertQueryFailed(AlipayAllocResp response, String code) {
        var service = service(response);
        var finish = service.syncFinish("A001", "P001", null);
        assertFalse(finish.isSyncSuccess());
        assertNull(finish.getFinishState());
        assertEquals(code, finish.getSyncErrorCode());
        var allocation = service.sync("A001", "P001", List.of(), null);
        assertFalse(allocation.isSyncSuccess());
        assertNull(allocation.getDetails());
    }

    private AlipayAllocService service(AlipayAllocResp response) {
        var client = (AlipayChannelClient) Proxy.newProxyInstance(AlipayChannelClient.class.getClassLoader(),
                new Class<?>[]{AlipayChannelClient.class}, (proxy, method, args) -> {
                    assertEquals("allocSync", method.getName());
                    return new DaxResult<>(0, response, null);
                });
        return new AlipayAllocService(client);
    }
}
