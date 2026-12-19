package cn.daxpay.open.channel.yeepay.strategy.complaint;

import cn.daxpay.open.channel.yeepay.client.YeepayChannelClient;
import cn.daxpay.open.channel.yeepay.client.credential.YeepaySdkCredential;
import cn.daxpay.open.channel.yeepay.client.req.YeepayComplaintReq;
import cn.daxpay.open.channel.yeepay.service.direct.YeepayDirectConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.complaint.ComplaintSyncContext;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.hutool.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class YeepayComplaintStrategyTest {

    @Test
    void keepsValidComplaintWhenAnotherRowHasWrongOwner() {
        var client = Mockito.mock(YeepayChannelClient.class);
        var direct = Mockito.mock(YeepayDirectConfigAssembler.class);
        var merchants = Mockito.mock(ChannelMerchantManager.class);
        var strategy = new YeepayComplaintStrategy(client, direct, merchants);
        var merchant = new ChannelMerchant().setProduct("yee_pay");
        merchant.setMchNo("M1");
        Mockito.when(merchants.findByChannelMchNo("Y1")).thenReturn(Optional.of(merchant));
        var credential = new YeepaySdkCredential();
        credential.setMerchantNo("E1");
        Mockito.when(direct.buildConfig("M1", "Y1", null)).thenReturn(credential);
        Mockito.when(client.complaint(Mockito.any())).thenAnswer(call -> {
            YeepayComplaintReq request = call.getArgument(0);
            assertEquals("E1", request.params().get("merchantNo"));
            assertEquals("WECHAT_BILL", request.params().get("complaintSource"));
            var result = new DaxResult<String>();
            result.setData(new JSONObject().set("code", "00000").set("count", 2).set("list", """
                    [{"complaintNo":"C1","merchantNo":"E2"},
                     {"complaintNo":"C2","merchantNo":"E1","complaintState":"PENDING",
                      "complaintTime":"2026-12-18 10:30:00","amount":"1.23"}]
                    """).toString());
            return result;
        });
        var items = new ArrayList<ComplaintSyncBo>();
        var failures = new ArrayList<String>();
        var date = OffsetDateTime.parse("2026-12-18T10:00:00+08:00");
        strategy.doSyncList(new ComplaintSyncContext().setMchNo("M1").setChannelMchNo("Y1")
                .setProduct("yee_pay").setPlatform("wechat").setStartTime(date).setEndTime(date)
                .setWithNegos(false).setResultConsumer(items::add).setFailureConsumer(failures::add));
        assertEquals(1, failures.size());
        assertEquals(1, items.size());
        assertEquals("C2", items.getFirst().getChannelComplaintId());
        assertEquals(123L, items.getFirst().getAmount());
    }
}
