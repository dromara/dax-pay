package cn.daxpay.open.device.virtual.dao;

import cn.daxpay.open.device.virtual.entity.DeviceVirtual;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 虚拟设备 Mapper
@Mapper
public interface VirtualDeviceMapper extends DaxJoinMapper<DeviceVirtual> {
}
