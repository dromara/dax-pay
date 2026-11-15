package cn.daxpay.open.payment.merchant.check.checker;

import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckService;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.payment.common.check.checker.MerchantConfigChecker;
import cn.daxpay.open.payment.common.check.enums.ConfigCheckCategoryEnum;
import cn.daxpay.open.payment.common.check.model.ConfigCheckItem;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/// # 通道商户检查器
///
/// 两个检测项(命中任一返回对应告警, 互斥不叠加):
/// 1. 无启用通道商户 => 告警(原有项, 口径不变)
/// 2. 存在启用但配置不完整的通道商户 => 告警(count=数量, 复用通道商户配置完整性聚合服务,
///    商户端上下文租户自动按 mch_no 隔离; 未实现检查器的产品不产生本项)
@Component
@Order(3)
@RequiredArgsConstructor
public class ChannelMerchantChecker implements MerchantConfigChecker {

    private final ChannelMerchantManager channelMerchantManager;
    private final ChannelMerchantConfigCheckService channelMerchantConfigCheckService;

    @Override
    public ConfigCheckCategoryEnum getCategory() {
        return ConfigCheckCategoryEnum.CHANNEL_MERCHANT;
    }

    @Override
    public ConfigCheckItem check(String mchNo) {
        List<ChannelMerchant> channels = channelMerchantManager.findAllByMchNo(mchNo);
        // 无通道商户 或 无启用的通道商户 => 告警
        List<ChannelMerchant> enabledChannels = channels.stream()
                .filter(ChannelMerchant::getEnable)
                .toList();
        if (enabledChannels.isEmpty()) {
            return ConfigCheckItem.of(
                    ConfigCheckCategoryEnum.CHANNEL_MERCHANT,
                    ConfigCheckCategoryEnum.CHANNEL_MERCHANT.getCode(),
                    "configCheck.channelMerchant.title",
                    "configCheck.channelMerchant.description",
                    "/mch/channel-merchant"
            ).setCount(channels.size());
        }
        // 存在启用但配置不完整的通道商户 => 告警(一次批量判定, 结果 null=未实现检查器不计入)
        Map<Long, ChannelMerchantConfigCheckResult> checkMap = channelMerchantConfigCheckService
                .batchCheckByRefs(enabledChannels.stream().map(ChannelMerchantRef::of).toList());
        long incompleteCount = enabledChannels.stream()
                .filter(c -> {
                    ChannelMerchantConfigCheckResult checkResult = checkMap.get(c.getId());
                    return Objects.nonNull(checkResult) && !checkResult.isConfigured();
                })
                .count();
        if (incompleteCount > 0) {
            return ConfigCheckItem.of(
                    ConfigCheckCategoryEnum.CHANNEL_MERCHANT,
                    "channel_merchant:incomplete",
                    "configCheck.channelMerchantIncomplete.title",
                    "configCheck.channelMerchantIncomplete.description",
                    "/mch/channel-merchant"
            ).setCount((int) incompleteCount);
        }
        return null;
    }
}
