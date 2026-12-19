package cn.daxpay.open.channel.alipay.param.direct;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 支付能力关联应用批量保存参数
///
/// 全量覆盖某通道商户下「支付能力 → 应用」的绑定关系：先清除旧记录，再按 items 批量插入。
/// items 为空表示清空该通道商户下所有绑定。
///
@Data
@Accessors(chain = true)
@Schema(title = "支付能力关联应用批量保存参数")
public class AlipayDirectAppCapabilityBatchParam {

    @NotBlank(message = "{validation.field.mchNo.notBlank}")
    @Schema(description = "商户号")
    private String mchNo;

    @NotBlank(message = "{validation.field.channelMchNo.notBlank}")
    @Schema(description = "通道商户号")
    private String channelMchNo;

    @Schema(description = "扫码支付产品，未提交保留原值，空串恢复当面付")
    private String qrProductCode;

    @Valid
    @Schema(description = "支付能力关联应用列表")
    private List<AlipayDirectAppCapabilityItem> items;
}
