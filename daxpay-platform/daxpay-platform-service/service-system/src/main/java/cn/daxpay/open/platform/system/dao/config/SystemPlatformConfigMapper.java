package cn.daxpay.open.platform.system.dao.config;

import cn.daxpay.open.platform.system.entity.config.platform.SystemPlatformConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 系统平台配置
///
@Mapper
public interface SystemPlatformConfigMapper extends DaxJoinMapper<SystemPlatformConfig> {
}
