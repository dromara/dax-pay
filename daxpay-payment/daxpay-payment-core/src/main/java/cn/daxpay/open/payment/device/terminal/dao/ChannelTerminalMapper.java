package cn.daxpay.open.payment.device.terminal.dao;

import cn.daxpay.open.payment.device.terminal.entity.DeviceChannelTerminal;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 通道终端台账
@Mapper
public interface ChannelTerminalMapper extends DaxJoinMapper<DeviceChannelTerminal> {
}
