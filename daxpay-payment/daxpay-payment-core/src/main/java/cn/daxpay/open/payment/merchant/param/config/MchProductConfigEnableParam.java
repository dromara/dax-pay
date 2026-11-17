package cn.daxpay.open.payment.merchant.param.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 商户支付产品启用状态参数
///
/// upsert 语义: 无显式配置时写入新行(平台开通/封禁), 有行时更新 enable。
@Data
@Accessors(chain = true)
public class MchProductConfigEnableParam {

    /// 商户号
    @NotBlank(message = "{validation.field.mchNo.notBlank}")
    private String mchNo;

    /// 产品编码
    @NotBlank(message = "{validation.field.product.notBlank}")
    private String product;

    /// 通道编码
    @NotBlank(message = "{validation.field.channel.notBlank}")
    private String channel;

    /// 是否可用
    private boolean enable;
}
