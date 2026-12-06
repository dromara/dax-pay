package cn.daxpay.open.payment.trade.alloc.auto.dao;

import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoRule;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 自动分账规则 Mapper
///
@Mapper
public interface AllocAutoRuleMapper extends DaxJoinMapper<AllocAutoRule> {
}
