package cn.daxpay.open.platform.capability.sensitiveword.dao;

import cn.daxpay.open.platform.capability.sensitiveword.entity.SystemSensitiveWordHit;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 敏感词命中 Mapper
///
@Mapper
public interface SystemSensitiveWordHitMapper extends DaxJoinMapper<SystemSensitiveWordHit> {
}

