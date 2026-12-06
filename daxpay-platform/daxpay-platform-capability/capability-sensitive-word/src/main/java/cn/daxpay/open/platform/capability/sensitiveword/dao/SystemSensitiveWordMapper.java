package cn.daxpay.open.platform.capability.sensitiveword.dao;

import cn.daxpay.open.platform.capability.sensitiveword.entity.SystemSensitiveWord;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 敏感词 Mapper
///
@Mapper
public interface SystemSensitiveWordMapper extends DaxJoinMapper<SystemSensitiveWord> {
}

