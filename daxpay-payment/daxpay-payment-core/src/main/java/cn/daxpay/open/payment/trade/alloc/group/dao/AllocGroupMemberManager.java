package cn.daxpay.open.payment.trade.alloc.group.dao;

import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/// # 分账组成员管理器
///
@Repository
public class AllocGroupMemberManager extends BaseManager<AllocGroupMemberMapper, AllocGroupMember> {

    /// 查询分账组全部成员(按主键升序, 与配置顺序一致)
    public List<AllocGroupMember> findAllByGroupId(Long groupId) {
        return lambdaQuery()
                .eq(AllocGroupMember::getGroupId, groupId)
                .orderByAsc(AllocGroupMember::getId)
                .list();
    }

    /// 批量查询多个分账组的成员(列表页成员数聚合用)
    public List<AllocGroupMember> findAllByGroupIds(Collection<Long> groupIds) {
        if (CollUtil.isEmpty(groupIds)) {
            return List.of();
        }
        return lambdaQuery()
                .in(AllocGroupMember::getGroupId, groupIds)
                .list();
    }

    /// 同组内接收方是否已存在(同组接收方不重复, 与唯一索引 uk_pay_alloc_group_member 一致)
    public boolean existsByGroupIdAndReceiverRefId(Long groupId, Long receiverRefId) {
        return lambdaQuery()
                .eq(AllocGroupMember::getGroupId, groupId)
                .eq(AllocGroupMember::getReceiverRefId, receiverRefId)
                .exists();
    }

    /// 统计分账组成员数(成员上限校验)
    public long countByGroupId(Long groupId) {
        return lambdaQuery()
                .eq(AllocGroupMember::getGroupId, groupId)
                .count();
    }

    /// 统计分账组成员比例合计(万分比)
    public int sumRatioByGroupId(Long groupId) {
        return this.findAllByGroupId(groupId).stream()
                .mapToInt(member -> member.getRatio() == null ? 0 : member.getRatio())
                .sum();
    }

    /// 按分账组级联删除全部成员(删组时调用)
    public boolean deleteByGroupId(Long groupId) {
        return deleteByField(AllocGroupMember::getGroupId, groupId);
    }
}
