package cn.daxpay.open.platform.system.dao.config;

import cn.daxpay.open.platform.system.entity.config.platform.SystemPlatformEncryptConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 系统平台加密配置
///
@Mapper
public interface SystemPlatformEncryptConfigMapper extends DaxJoinMapper<SystemPlatformEncryptConfig> {
}
