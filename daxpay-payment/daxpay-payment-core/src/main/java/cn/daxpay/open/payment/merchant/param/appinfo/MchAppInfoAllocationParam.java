package cn.daxpay.open.payment.merchant.param.appinfo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 商户应用码牌默认分账参数
///
/// 聚焦入参: 只承载应用号与码牌默认分账开关, 避免为修改单个布尔值提交整个应用信息而覆盖并发修改。
@Data
@Accessors(chain = true)
@Schema(title = "商户应用码牌默认分账参数")
public class MchAppInfoAllocationParam {

    /// 应用号
    @Schema(description = "应用号")
    @NotBlank(message = "{validation.field.appId.notBlank}")
    private String appId;

    /// 码牌扫码付默认分账
    ///
    /// 无 allocation 对应的 i18n 校验词条, 故不写 message 走框架默认提示(本次不新增 i18n 资源)。
    @Schema(description = "码牌扫码付默认分账")
    @NotNull
    private Boolean allocation;
}
