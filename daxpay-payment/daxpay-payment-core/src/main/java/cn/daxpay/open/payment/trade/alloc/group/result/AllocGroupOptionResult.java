package cn.daxpay.open.payment.trade.alloc.group.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 分账组下拉选项
///
/// 供发起分账"按分账组"、自动分账规则"使用的分账组"选择器使用, 只返回识别所需精简字段。
@Data
@Accessors(chain = true)
@Schema(title = "分账组下拉选项")
public class AllocGroupOptionResult {

    /// 主键
    @Schema(description = "主键")
    private Long id;

    /// 分账组编号
    @Schema(description = "分账组编号")
    private String groupNo;

    /// 分账组名称
    @Schema(description = "分账组名称")
    private String name;

    /// 是否默认组
    @Schema(description = "是否默认组")
    private Boolean defaultGroup;
}
