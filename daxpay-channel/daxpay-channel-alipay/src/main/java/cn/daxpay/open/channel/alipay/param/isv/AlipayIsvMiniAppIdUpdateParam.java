package cn.daxpay.open.channel.alipay.param.isv;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 子商户小程序应用ID更新参数
///
/// 用于单独设置或变更支付宝服务商通道商户的小程序应用ID(JSAPI 支付的 op_app_id)。
/// 与 app_auth_token 独立: 令牌影响调用授权, 小程序应用ID影响拉起收银台的小程序。
///
@Data
@Accessors(chain = true)
@Schema(title = "子商户小程序应用ID更新参数")
public class AlipayIsvMiniAppIdUpdateParam {

    /// 通道商户号
    @Schema(description = "通道商户号")
    @NotBlank(message = "{validation.field.channelMchNo.notBlank}")
    private String channelMchNo;

    /// 小程序应用ID(允许留空, 置空后回落服务商应用默认值)
    @Schema(description = "小程序应用ID(留空回落服务商应用默认值)")
    private String miniAppId;
}
