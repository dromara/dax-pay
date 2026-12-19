package cn.daxpay.open.payment.common.check.channel;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Set;

/// # 通道商户配置完整性检查结果
///
/// 三态语义由持有方表达:
/// - `configured=true`: 已配置完整
/// - `configured=false` + `missingFields` 非空: 待配置(缺失字段码清单, 前端 i18n 翻译)
/// - 结果整体为 `null`(无检查器实现/检查器异常降级): 未实现检查, 前端不渲染
@Data
@Accessors(chain = true)
public class ChannelMerchantConfigCheckResult {

    private String upstreamMchNo;

    /// 仅直接接入支付能力检查的产品填充，空集合与未支持分开
    private List<String> usableCapabilities;

    /// 是否已配置完整
    private boolean configured;

    /// 缺失字段码列表([ChannelConfigFieldEnum#getCode], 已配置时为空列表)
    private List<String> missingFields = List.of();

    /// 基础路由只有渠道，没有明确能力，不猜测缺失项
    public List<String> unresolved(Set<String> used, Set<String> supported) {
        if (used == null || supported == null || usableCapabilities == null) {
            return List.of();
        }
        return used.stream()
                .filter(code -> code != null && !code.isBlank() && supported.contains(code) && !usableCapabilities.contains(code))
                .sorted().toList();
    }

    /// 构建已配置结果
    public static ChannelMerchantConfigCheckResult configured() {
        return new ChannelMerchantConfigCheckResult()
                .setConfigured(true)
                .setMissingFields(List.of());
    }

    /// 构建待配置结果(缺失字段码列表)
    public static ChannelMerchantConfigCheckResult unconfigured(List<ChannelConfigFieldEnum> missingFields) {
        return new ChannelMerchantConfigCheckResult()
                .setConfigured(false)
                .setMissingFields(missingFields.stream().map(ChannelConfigFieldEnum::getCode).toList());
    }
}
