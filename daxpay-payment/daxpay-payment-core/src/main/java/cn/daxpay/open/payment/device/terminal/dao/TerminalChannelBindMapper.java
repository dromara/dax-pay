package cn.daxpay.open.payment.device.terminal.dao;

import cn.daxpay.open.payment.device.terminal.entity.DeviceTerminalChannelBind;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户终端-通道终端绑定
@Mapper
public interface TerminalChannelBindMapper extends DaxJoinMapper<DeviceTerminalChannelBind> {
}
