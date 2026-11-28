package cn.daxpay.open.payment.trade.alloc.auto.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 自动分账任务主键参数
///
@Data
@Accessors(chain = true)
@Schema(title = "自动分账任务主键参数")
public class AllocAutoTaskIdParam {

    /// 主键
    @NotNull(message = "{validation.field.id.notNull}")
    @Schema(description = "主键")
    private Long id;
}
