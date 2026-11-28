package cn.daxpay.open.payment.trade.alloc.group.bo;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 按分账组计算出的单条分账明细
///
/// 由组成员(快照) + 可分基数按比例折算得到, 供分账建单落明细:
/// [#ratio] 为成员比例快照(万分比), [#amount] 为向下取整后的分账金额(分)。
@Data
@Accessors(chain = true)
public class AllocGroupAllocItemBo {

    /// 接收方档案主键(追溯用)
    private Long receiverRefId;

    /// 接收方类型
    /// @see cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum
    private String receiverType;

    /// 接收方账号
    private String receiverAccount;

    /// 接收方名称
    private String receiverName;

    /// 绑定应用AppId
    private String channelAppId;

    /// 分账比例快照(万分比)
    private Integer ratio;

    /// 分账金额(分, 向下取整)
    private Long amount;
}
