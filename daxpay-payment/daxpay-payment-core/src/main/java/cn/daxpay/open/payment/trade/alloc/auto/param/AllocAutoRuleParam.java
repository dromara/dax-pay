package cn.daxpay.open.payment.trade.alloc.auto.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 自动分账规则保存参数
///
/// 保存语义为 upsert: 按 [appId] + [channelMchNo] 定位, 已存在则只更新
/// 分账组/开关/延迟, 不存在则新增; 应用与通道商户组合保存后不可变更。
///
/// [delaySeconds] 入参范围 0~604800(7 天), 实际落库值为与通道最小间隔取大后的值
/// (微信 0 秒 / 支付宝 30 秒 / 抖音 60 秒), 避免规则配得比通道允许的更早而被通道拒绝。
@Data
@Accessors(chain = true)
@Schema(title = "自动分账规则保存参数")
public class AllocAutoRuleParam {

    /// 主键(预留: 当前保存走应用+通道商户 upsert, 无需传入)
    @Schema(description = "主键")
    private Long id;

    /// 应用号(必填, 须属于该商户)
    @NotBlank(message = "{validation.field.appId.notBlank}")
    @Size(max = 64, message = "{validation.field.appId.size64}")
    @Schema(description = "应用号")
    private String appId;

    /// 通道商户号(必填, 商户端须属于当前商户)
    @NotBlank(message = "{validation.field.channelMchNo.notBlank}")
    @Size(max = 64, message = "{validation.field.channelMchNo.size}")
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 分账组ID(必填, 组须属于该通道商户)
    @NotNull(message = "{validation.field.groupNo.notBlank}")
    @Schema(description = "分账组ID")
    private Long groupId;

    /// 是否启用(为空按 true 处理)
    @Schema(description = "是否启用")
    private Boolean enabled;

    /// 延迟分账秒数(为空按 1800 即 30 分钟处理; 范围 0~604800)
    @Min(value = 0, message = "{validation.field.allocAutoDelay.min}")
    @Max(value = 604800, message = "{validation.field.allocAutoDelay.max}")
    @Schema(description = "延迟分账秒数")
    private Integer delaySeconds;
}
