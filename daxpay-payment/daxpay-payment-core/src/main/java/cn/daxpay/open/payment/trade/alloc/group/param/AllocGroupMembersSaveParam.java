package cn.daxpay.open.payment.trade.alloc.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 分账组成员全量覆盖参数
///
/// 按分账组主键(定位口径与详情一致)覆盖成员集合: 提交的 [#members] 即该组最终保留的成员,
/// 按提交顺序落库; [#members] 为空表示清空全部成员。成员校验与单条添加同口径, 全部通过后才替换旧成员。
@Data
@Accessors(chain = true)
@Schema(title = "更新分账组成员参数")
public class AllocGroupMembersSaveParam {

    /// 分账组主键(必填)
    @NotNull(message = "{validation.field.id.notNull}")
    @Schema(description = "分账组主键")
    private Long id;

    /// 成员行集合(全量覆盖; 为空表示清空全部成员)
    @Size(max = 50, message = "{validation.field.receivers.size}")
    @Valid
    @Schema(description = "提交的名单将替换全部成员，传空名单会清空。")
    private List<AllocGroupMemberItemParam> members;
}
