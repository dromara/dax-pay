package cn.daxpay.open.payment.trade.alloc.group.dao;

import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 分账组成员 Mapper
///
@Mapper
public interface AllocGroupMemberMapper extends DaxJoinMapper<AllocGroupMember> {
}
