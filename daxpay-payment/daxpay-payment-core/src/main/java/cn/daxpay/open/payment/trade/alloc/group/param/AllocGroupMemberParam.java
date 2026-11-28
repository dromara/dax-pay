package cn.daxpay.open.payment.trade.alloc.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 分账组成员保存参数
///
/// 新增: [#groupNo] + [#receiverRefId] + [#ratio] 必填, 接收方须属于组所属通道商户且状态为已绑定;
/// 修改: [#id] + [#ratio] 必填, 只允许改比例(成员与接收方不可变更)。
@Data
@Accessors(chain = true)
@Schema(title = "分账组成员保存参数")
public class AllocGroupMemberParam {

    /// 主键(修改必填)
    @Schema(description = "主键")
    private Long id;

    /// 分账组编号(新增必填)
    @Size(max = 32, message = "{validation.field.groupNo.size}")
    @Schema(description = "分账组编号")
    private String groupNo;

    /// 接收方档案主键(新增必填)
    @Schema(description = "接收方档案主键")
    private Long receiverRefId;

    /// 分账比例(万分比, 0~10000)
    @Min(value = 0, message = "{validation.field.ratio.min}")
    @Max(value = 10000, message = "{validation.field.ratio.max}")
    @Schema(description = "分账比例(万分比)")
    private Integer ratio;
}
