package cn.daxpay.open.payment.trade.alloc.group.service;

import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupManager;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupMemberManager;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 分账配置清理服务(通道商户删除级联)
///
/// 通道商户删除时, 逻辑删除该通道商户下的分账配置:
/// 分账组(`pay_alloc_group`)与组成员(`pay_alloc_group_member`)。
/// 分账单(`pay_alloc_order`/`pay_alloc_detail`)与自动任务执行记录**保留**(历史对账依据,
/// 与历史订单的 `channel_mch_no` 冗余保留同口径)。
///
/// ## 为什么不用 [cn.daxpay.open.payment.strategy.merchant.ChannelMerchantCleanupStrategy]
/// 该 SPI 按 `product` 一对一查找, 实现类分布在通道子模块, 只负责清理通道私有扩展表(扩展表/密钥配置);
/// 而分账组是平台级配置, 仅按 `channelMchNo` 关联且与 `product` 无关,
/// 按产品维度注册需要为每个产品重复实现(且新产品接入即漏), 故在
/// [cn.daxpay.open.payment.merchant.service.channel.ChannelMerchantService] 的删除链路中统一清理,
/// 与同处的路由/网关/终端台账级联同层。
///
/// TODO 自动分账规则(`pay_alloc_auto_rule`)随自动分账域接入后在此追加清理(plus 同链路),
///      当前 open 侧尚未移植自动分账域, 暂不引用其 Manager。
///
/// 幂等: 组成员按组主键、组按通道商户号逻辑删除, 重复调用不产生副作用。
@Service
@RequiredArgsConstructor
public class AllocGroupCleanupService {

    private final AllocGroupManager allocGroupManager;
    private final AllocGroupMemberManager allocGroupMemberManager;

    /// 按通道商户号级联逻辑删除分账配置(组 → 组成员)
    ///
    /// 组成员表无 `channel_mch_no` 冗余, 只能先取组主键再按 `group_id` 级联。
    ///
    /// @param channelMchNo 通道商户号
    public void deleteByChannelMchNo(String channelMchNo) {
        if (StrUtil.isBlank(channelMchNo)) {
            return;
        }
        List<Long> groupIds = allocGroupManager.findAllByField(AllocGroup::getChannelMchNo, channelMchNo)
                .stream()
                .map(AllocGroup::getId)
                .toList();
        if (!groupIds.isEmpty()) {
            allocGroupMemberManager.deleteByFields(AllocGroupMember::getGroupId, groupIds);
        }
        allocGroupManager.deleteByField(AllocGroup::getChannelMchNo, channelMchNo);
    }
}
