package cn.daxpay.open.platform.system.dao.mobile;

import cn.daxpay.open.platform.system.entity.mobile.MobileApp;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 移动端应用配置 Mapper
@Mapper
public interface MobileAppMapper extends DaxJoinMapper<MobileApp> {
}
