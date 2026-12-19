package cn.daxpay.open.payment.trade.alloc.group.bo;

import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/// # 按分账组发起分账的解析结果
///
/// [#group] 为命中的分账组(建单时落 group_id), [#items] 为过滤 + 比例折算后的有效明细(至少一条)。
@Data
@Accessors(chain = true)
public class AllocGroupAllocBo {

    /// 命中的分账组
    private AllocGroup group;

    /// 有效分账明细(已剔除不可用成员与 0 金额成员)
    private List<AllocGroupAllocItemBo> items = new ArrayList<>();

    /// 只用于预览说明，不参与分账入账。
    private List<Skipped> skipped = new ArrayList<>();

    public record Skipped(AllocGroupMember member, String reason) {}
}
