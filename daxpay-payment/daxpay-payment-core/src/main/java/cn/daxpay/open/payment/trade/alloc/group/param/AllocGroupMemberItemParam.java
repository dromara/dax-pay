package cn.daxpay.open.payment.trade.alloc.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 分账组成员项参数(批量提交用)
///
/// 「新建分账组带成员」与「成员全量覆盖」共用的成员行: 只含接收方与比例, 组的定位由外层参数决定;
/// 比例口径与单条添加一致(万分比 0~10000, 0 表示不参与分账), 接收方归属/绑定状态由服务层按组所属通道商户校验。
@Data
@Accessors(chain = true)
@Schema(title = "分账组成员项参数")
public class AllocGroupMemberItemParam {

    /// 接收方档案主键(须属于组所属通道商户且已绑定)
    @Schema(description = "接收方档案主键")
    private Long receiverRefId;

    /// 分账比例(万分比, 0~10000)
    @Min(value = 0, message = "{validation.field.ratio.min}")
    @Max(value = 10000, message = "{validation.field.ratio.max}")
    @Schema(description = "分账比例(万分比)")
    private Integer ratio;
}
