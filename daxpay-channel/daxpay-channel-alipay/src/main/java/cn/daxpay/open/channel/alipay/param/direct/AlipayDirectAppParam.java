package cn.daxpay.open.channel.alipay.param.direct;

import cn.daxpay.open.platform.core.validation.ValidationGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 支付宝直连商户应用保存参数
///
/// 保存/更新支付宝直连商户应用时接收的请求参数，含商户号、通道商户号、应用名称和支付宝应用ID。
///
@Data
@Accessors(chain = true)
@Schema(title = "支付宝直连商户应用保存参数")
public class AlipayDirectAppParam {

    @NotNull(message = "{validation.field.id.notNull}", groups = ValidationGroup.edit.class)
    @Schema(description = "主键,新增时不传")
    private Long id;

    @NotBlank(message = "{validation.field.mchNo.notBlank}")
    @Schema(description = "商户号")
    private String mchNo;

    @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}")
    @Schema(description = "通道商户号")
    private String channelMchNo;

    @NotBlank(message = "{validation.field.appName.notBlank}")
    @Schema(description = "应用名称")
    private String appName;

    @NotBlank(message = "{validation.field.aliAppId.notBlank}")
    @Schema(description = "支付宝应用ID")
    private String aliAppId;

    @NotBlank(message = "{validation.field.appType.notBlank}")
    @Schema(description = "应用类型: mini_program-小程序 mobile_app-移动应用 web_app-网站应用")
    private String appType;

    @Schema(description = "小程序应用ID(JSAPI支付使用, 留空回落到支付宝应用ID)")
    private String miniAppId;
}
