package cn.daxpay.open.plugin.risk.dao;

import cn.daxpay.open.plugin.risk.entity.PayRiskHit;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 风险命中 Mapper
///
@Mapper
public interface PayRiskHitMapper extends DaxJoinMapper<PayRiskHit> {
}
