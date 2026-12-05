package cn.daxpay.open.payment.trade.complaint.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉完结参数(带通道处理结果)
///
/// 支付宝 RiskGO 完结必须提交处理结果码, 部分结果码还要求填写处理说明;
/// 其他通道无需结果码, 仍可使用无参完结接口。
@Data
@Accessors(chain = true)
@Schema(title = "投诉完结参数")
public class ComplaintFinishResultParam {

    /// 投诉单ID
    @NotNull(message = "{validation.field.id.notNull}")
    @Schema(description = "投诉单ID")
    private Long id;

    /// 处理结果码(支付宝六种结果码之一)
    @Schema(description = "处理结果码")
    private String resultCode;

    /// 处理说明(部分结果码必填)
    @Schema(description = "处理说明")
    private String content;
}
