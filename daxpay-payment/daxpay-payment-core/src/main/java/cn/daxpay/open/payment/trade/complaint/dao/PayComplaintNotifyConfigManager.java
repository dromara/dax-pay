package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNotifyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// # 投诉回调配置管理器
///
@Repository
public class PayComplaintNotifyConfigManager extends BaseManager<PayComplaintNotifyConfigMapper,
        PayComplaintNotifyConfig> {

    /// 直连配置: 按商户 + 通道 + 平台 + 渠道商户号定位(一个微信商户号一行)
    public Optional<PayComplaintNotifyConfig> findDirect(String mchNo, String channel, String platform,
                                                         String channelMchNo) {
        return lambdaQuery()
                .eq(PayComplaintNotifyConfig::getMchNo, mchNo)
                .eq(PayComplaintNotifyConfig::getChannel, channel)
                .eq(PayComplaintNotifyConfig::getPlatform, platform)
                .eq(PayComplaintNotifyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 服务商配置: 按商户 + 通道 + 平台 + 产品定位(一个服务商一行, 不区分渠道商户)
    public Optional<PayComplaintNotifyConfig> findIsv(String mchNo, String channel, String platform,
                                                      String product) {
        return lambdaQuery()
                .eq(PayComplaintNotifyConfig::getMchNo, mchNo)
                .eq(PayComplaintNotifyConfig::getChannel, channel)
                .eq(PayComplaintNotifyConfig::getPlatform, platform)
                .eq(PayComplaintNotifyConfig::getProduct, product)
                .isNull(PayComplaintNotifyConfig::getChannelMchNo)
                .oneOpt();
    }

    /// 已启用回调的配置(注册失败补偿/运维排查)
    public List<PayComplaintNotifyConfig> findAllEnabled(String channel, String platform) {
        return lambdaQuery()
                .eq(PayComplaintNotifyConfig::getChannel, channel)
                .eq(PayComplaintNotifyConfig::getPlatform, platform)
                .eq(PayComplaintNotifyConfig::getEnabled, true)
                .list();
    }
}
