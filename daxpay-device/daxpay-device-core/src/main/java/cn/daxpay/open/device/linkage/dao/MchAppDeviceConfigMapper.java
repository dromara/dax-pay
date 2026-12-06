package cn.daxpay.open.device.linkage.dao;

import cn.daxpay.open.device.linkage.entity.DeviceMchAppConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户应用设备联动配置 Mapper
@Mapper
public interface MchAppDeviceConfigMapper extends DaxJoinMapper<DeviceMchAppConfig> {
}
