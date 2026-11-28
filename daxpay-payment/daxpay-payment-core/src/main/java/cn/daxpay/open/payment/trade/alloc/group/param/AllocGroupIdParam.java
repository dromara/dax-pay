package cn.daxpay.open.payment.trade.alloc.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 分账组主键参数
///
/// 删除分账组/设默认/取消默认/移除成员等只按主键操作的接口沿用 JSON 请求体传参口径。
@Data
@Accessors(chain = true)
@Schema(title = "分账组主键参数")
public class AllocGroupIdParam {

    /// 主键(分账组ID或成员ID)
    @NotNull(message = "{validation.field.id.notNull}")
    @Schema(description = "主键")
    private Long id;
}
