package cn.daxpay.open.payment.trade.alloc.group.result;

import cn.daxpay.open.platform.core.result.BaseResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 分账组成员结果
///
/// [#bindStatus] 为成员引用的接收方档案当前绑定状态(实时查询, 非快照):
/// 档案不存在(已删除)按"已解绑"处理, 该类成员不参与分账, 需重新绑定后再用。
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(title = "分账组成员结果")
public class AllocGroupMemberResult extends BaseResult {

    /// 所属分账组编号
    @Schema(description = "所属分账组编号")
    private String groupNo;

    /// 接收方档案主键
    @Schema(description = "接收方档案主键")
    private Long receiverRefId;

    /// 接收方类型
    /// @see cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum
    @Schema(description = "接收方类型")
    private String receiverType;

    /// 接收方账号
    @Schema(description = "接收方账号")
    private String receiverAccount;

    /// 接收方名称
    @Schema(description = "接收方名称")
    private String receiverName;

    /// 绑定应用AppId
    @Schema(description = "绑定应用AppId")
    private String channelAppId;

    /// 分账比例(万分比)
    @Schema(description = "分账比例(万分比)")
    private Integer ratio;

    /// 接收方当前绑定状态(实时值, 非绑定不可参与分账)
    /// @see cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverStatusEnum
    @Schema(description = "接收方当前绑定状态")
    private String bindStatus;
}
