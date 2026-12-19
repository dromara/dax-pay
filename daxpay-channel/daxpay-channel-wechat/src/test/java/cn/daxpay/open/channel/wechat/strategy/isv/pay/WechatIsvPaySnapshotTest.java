package cn.daxpay.open.channel.wechat.strategy.isv.pay;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvConfigAssembler;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WechatIsvPaySnapshotTest {

    @Test
    void requestSelectsNewSubAppButRetryKeepsTheActualApp() {
        var configs = new WechatIsvConfigAssembler(null, null, null) {
            @Override
            public WechatSdkCredential buildPayConfig(String mchNo, String channelMchNo, String capability,
                                                       String channelAppId, boolean replay) {
                assertEquals(replay ? "sp" : "sub", channelAppId);
                var credential = new WechatSdkCredential();
                credential.setWxAppId("sp");
                if (!replay) {
                    credential.setSubAppId(channelAppId);
                }
                return credential;
            }
        };
        var strategy = new WechatIsvPayStrategy(null, configs);
        var param = new NormalPayParam();
        param.setChannelAppId("sub");
        var context = new PayStrategyContext().setPayParam(param);
        strategy.doBeforePay(context);
        assertEquals("sub", param.getChannelAppId());
        context.setChannelAppId("sp");
        strategy.doBeforePay(context);
        assertEquals("sp", param.getChannelAppId());
    }
}
