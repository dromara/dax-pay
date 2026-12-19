package cn.daxpay.open.device.virtual.client.result;

import io.swagger.v3.oas.annotations.media.Schema;

/// # 收款联动自检快照
///
/// 只描述设备绑定和应用默认值。开关未知时不推断为开启。
@Schema(title = "虚拟设备收款联动自检")
public record VirtualDevicePaymentConfig(
        @Schema(description = "已绑定应用") boolean appBound,
        @Schema(description = "已绑定门店") boolean storeBound,
        @Schema(description = "应用默认播报开关") Boolean broadcastEnable,
        @Schema(description = "应用默认打印开关") Boolean printEnable) {
}
