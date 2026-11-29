package cn.daxpay.open.device.merchant.param.audio;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 收款设备认领参数(商户端)
///
/// 商户将平台库存设备(未绑定商户)按设备号认领到自己商户名下。
/// 应用与门店为可选归属, 认领时一并落库可省去事后二次设置;
/// 留空则播报/打印不限定应用、不参与门店级匹配(与码牌认领同口径)。
@Data
@Accessors(chain = true)
@Schema(title = "收款设备认领参数(商户端)")
public class MchVirtualDeviceClaimParam {

    /// 设备号(设备 APP 上显示; 也支持直接粘贴激活二维码内容 daxpay:activate:{sn})
    @Schema(description = "设备号")
    @NotBlank(message = "{validation.field.deviceNo.notBlank}")
    private String deviceNo;

    /// 关联应用号(可空, 空=未分配)
    @Schema(description = "关联应用号(可空=未分配)")
    @Size(max = 50, message = "{validation.field.appId.size}")
    private String appId;

    /// 绑定门店号(可空; 有值须归属本商户)
    @Schema(description = "绑定门店号(可空)")
    @Size(max = 32, message = "{validation.field.storeNo.size32}")
    private String storeNo;
}
