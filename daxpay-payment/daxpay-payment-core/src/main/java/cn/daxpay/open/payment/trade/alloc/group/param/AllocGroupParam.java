package cn.daxpay.open.payment.trade.alloc.group.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 分账组保存参数
///
/// 新增: [#channelMchNo] + [#name] 必填, [#defaultGroup] 可选(该通道商户下第一个组自动设为默认);
/// 修改: [#id] + [#name] 必填, [#channelMchNo] 不可变更(组归属通道商户建组后锁定)。
@Data
@Accessors(chain = true)
@Schema(title = "分账组保存参数")
public class AllocGroupParam {

    /// 主键(修改必填)
    @Schema(description = "主键")
    private Long id;

    /// 通道商户号(新增必填, 修改忽略)
    @Size(max = 64, message = "{validation.field.channelMchNo.size}")
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 分账组名称(同通道商户下唯一)
    @NotBlank(message = "{validation.field.groupName.notBlank}")
    @Size(max = 64, message = "{validation.field.groupName.size}")
    @Schema(description = "分账组名称")
    private String name;

    /// 是否设为默认组(新增可选, 该通道商户下第一个组自动设为默认)
    @Schema(description = "是否默认组")
    private Boolean defaultGroup;
}
