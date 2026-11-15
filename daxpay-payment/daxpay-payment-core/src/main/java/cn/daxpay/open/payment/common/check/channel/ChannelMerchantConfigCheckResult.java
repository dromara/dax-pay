package cn.daxpay.open.payment.common.check.channel;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 通道商户配置完整性检查结果
///
/// 三态语义由持有方表达:
/// - `configured=true`: 已配置完整
/// - `configured=false` + `missingFields` 非空: 待配置(缺失字段码清单, 前端 i18n 翻译)
/// - 结果整体为 `null`(无检查器实现/检查器异常降级): 未实现检查, 前端不渲染
@Data
@Accessors(chain = true)
public class ChannelMerchantConfigCheckResult {

    /// 是否已配置完整
    private boolean configured;

    /// 缺失字段码列表([ChannelConfigFieldEnum#getCode], 已配置时为空列表)
    private List<String> missingFields = List.of();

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
