package cn.daxpay.open.channel.dougong.strategy.complaint;

import cn.daxpay.open.channel.dougong.client.DougongChannelClient;
import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;
import cn.daxpay.open.channel.dougong.service.isv.DougongIsvConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.ComplaintSyncContext;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintManager;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DougongComplaintStrategyTest {

    private final DougongChannelClient client = Mockito.mock(DougongChannelClient.class);
    private final DougongIsvConfigAssembler assembler = Mockito.mock(DougongIsvConfigAssembler.class);
    private final ChannelMerchantManager merchantManager = Mockito.mock(ChannelMerchantManager.class);
    private final DougongComplaintStrategy strategy = new DougongComplaintStrategy(
            client, assembler, merchantManager, Mockito.mock(PayComplaintManager.class));

    @BeforeEach
    void setUp() {
        var merchant = new ChannelMerchant().setProduct("dougong_pay");
        merchant.setMchNo("M1");
        Mockito.when(merchantManager.findByChannelMchNo("D1")).thenReturn(Optional.of(merchant));
        var credential = new DougongSdkCredential();
        credential.setMerchantNo("H1");
        Mockito.when(assembler.buildConfig("M1", "D1", null)).thenReturn(credential);
    }

    @Test
    void queriesAlipayWithBoundMerchantAndKeepsTerminalStatus() {
        Mockito.when(client.complaint(Mockito.any())).thenAnswer(call -> {
            cn.daxpay.open.channel.dougong.client.req.DougongComplaintReq request = call.getArgument(0);
            assertEquals("alipay-list", request.operation());
            assertEquals("H1", request.params().get("huifu_id"));
            return result("H1");
        });
        var complaint = strategy.doSyncList(context()).getFirst();
        assertEquals("alipay", complaint.getPlatform());
        assertEquals("finished", complaint.getStatus());
        assertEquals(100L, complaint.getAmount());
        assertFalse(strategy.hasAbility(ComplaintPlatformEnum.ALIPAY, ComplaintAbility.REPLY));
    }

    @Test
    void rejectsComplaintForAnotherHuifuMerchant() {
        Mockito.when(client.complaint(Mockito.any())).thenReturn(result("H2"));
        assertThrows(BizInfoException.class, () -> strategy.doSyncList(context()));
    }

    private ComplaintSyncContext context() {
        var date = OffsetDateTime.parse("2026-12-18T10:00:00+08:00");
        return new ComplaintSyncContext().setMchNo("M1").setChannelMchNo("D1").setProduct("dougong_pay")
                .setPlatform("alipay").setStartTime(date).setEndTime(date).setWithNegos(false);
    }

    private DaxResult<String> result(String huifuId) {
        String complaints = """
                [{"complaint_id":"C1","huifu_id":"%s","complaint_state":"A-DROP_COMPLAIN",
                  "complaint_time":"2026-12-18T10:00:00+08:00","amount":"100"}]
                """.formatted(huifuId);
        var result = new DaxResult<String>();
        result.setCode(0);
        result.setData(new JSONObject().set("resp_code", "00000000").set("total_count", "1").set("complaint_list", complaints).toString());
        return result;
    }
}
