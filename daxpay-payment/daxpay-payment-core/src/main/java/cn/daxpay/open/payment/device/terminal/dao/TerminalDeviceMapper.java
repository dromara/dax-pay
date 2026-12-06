package cn.daxpay.open.payment.device.terminal.dao;

import cn.daxpay.open.payment.device.terminal.entity.DeviceTerminal;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户终端
@Mapper
public interface TerminalDeviceMapper extends DaxJoinMapper<DeviceTerminal> {
}
