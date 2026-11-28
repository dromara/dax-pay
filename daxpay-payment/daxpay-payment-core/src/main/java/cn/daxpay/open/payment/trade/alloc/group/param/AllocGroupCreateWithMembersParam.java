package cn.daxpay.open.payment.trade.alloc.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 分账组创建(带成员)参数
///
/// 组字段口径与 [AllocGroupParam] 的新增一致(通道商户/组名/是否默认), [#members] 可空, 为空等价于仅建空组。
/// 建组与全部成员在同一事务内落库: 任一成员校验失败整组回滚, 不会留下半成品组。
@Data
@Accessors(chain = true)
@Schema(title = "分账组创建(带成员)参数")
public class AllocGroupCreateWithMembersParam {

    /// 通道商户号(新增必填)
    @Size(max = 64, message = "{validation.field.channelMchNo.size}")
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 分账组名称(同通道商户下唯一)
    @NotBlank(message = "{validation.field.groupName.notBlank}")
    @Size(max = 64, message = "{validation.field.groupName.size}")
    @Schema(description = "分账组名称")
    private String name;

    /// 是否设为默认组(该通道商户下第一个组自动设为默认)
    @Schema(description = "是否默认组")
    private Boolean defaultGroup;

    /// 成员行集合(可空; 按提交顺序落库, 上限与单条添加一致)
    @Size(max = 50, message = "{validation.field.receivers.size}")
    @Valid
    @Schema(description = "成员行集合")
    private List<AllocGroupMemberItemParam> members;
}
