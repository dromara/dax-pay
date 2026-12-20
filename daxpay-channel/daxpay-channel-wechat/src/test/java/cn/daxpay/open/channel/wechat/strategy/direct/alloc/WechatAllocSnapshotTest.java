package cn.daxpay.open.channel.wechat.strategy.direct.alloc;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.service.direct.WechatDirectConfigAssembler;
import cn.daxpay.open.channel.wechat.service.payment.alloc.WechatAllocService;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyContext;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WechatAllocSnapshotTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void missingAppStopsPreviewAndAllocationBeforeConfigLookup(String appId) {
        var strategy = new WechatAllocStrategy(null, null, null);
        var context = new AllocStrategyContext().setChannelAppId(appId).setDetails(List.of());
        assertThrows(BizInfoException.class, () -> strategy.doValidateParam(context));
        assertThrows(BizInfoException.class, () -> strategy.doAlloc(context));
    }

    @Test
    void allocationUsesOriginalAppWhileFinishAndSyncStillWorkWithoutIt() {
        var configs = new WechatDirectConfigAssembler(null, null, null) {
            @Override
            public WechatSdkCredential buildConfig(String mchNo, String channelMchNo, String capability, String appId) {
                var credential = new WechatSdkCredential();
                credential.setWxAppId(appId == null ? "new-binding" : appId);
                return credential;
            }
        };
        var result = new AllocResultBo();
        var channel = new WechatAllocService(null) {
            @Override
            public AllocResultBo alloc(List<AllocDetailInfo> details, String allocNo, String transactionId,
                                       Boolean unfreezeUnsplit, WechatSdkCredential credential) {
                assertEquals("old-app", credential.getWxAppId());
                return result;
            }

            @Override
            public AllocResultBo finish(String allocNo, String transactionId, WechatSdkCredential credential) {
                return result;
            }

            @Override
            public AllocResultBo sync(String allocNo, String transactionId, WechatSdkCredential credential) {
                return result;
            }
        };
        var context = new AllocStrategyContext().setAllocOrder(new AllocOrder())
                .setDetails(List.of()).setChannelAppId("old-app");
        var strategy = new WechatAllocStrategy(channel, configs, null);
        assertSame(result, strategy.doAlloc(context));
        context.setChannelAppId(null);
        assertSame(result, strategy.doFinish(context));
        assertSame(result, strategy.doSync(context));
    }
}
