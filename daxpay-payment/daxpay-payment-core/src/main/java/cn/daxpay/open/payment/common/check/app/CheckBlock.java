package cn.daxpay.open.payment.common.check.app;

import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 应用支付配置检查块
///
/// 应用级三卡(路由/网关聚合/收银台)的单块检查结果, 三态语义同通道商户检查:
/// `configured=true` 已配置 / `configured=false`+缺失字段码 待配置。
@Data
@Accessors(chain = true)
public class CheckBlock {

    /// 是否已配置完整
    private boolean configured;

    /// 缺失字段码列表([ChannelConfigFieldEnum#getCode], 已配置时为空列表)
    private List<String> missingFields = List.of();

    /// 构建已配置块
    public static CheckBlock configured() {
        return new CheckBlock()
                .setConfigured(true)
                .setMissingFields(List.of());
    }

    /// 构建待配置块(缺失字段码)
    public static CheckBlock unconfigured(ChannelConfigFieldEnum... missingFields) {
        return new CheckBlock()
                .setConfigured(false)
                .setMissingFields(List.of(missingFields).stream().map(ChannelConfigFieldEnum::getCode).toList());
    }
}
