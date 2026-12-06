package cn.daxpay.open.payment.device.qrcode.dao;

import cn.daxpay.open.payment.device.qrcode.entity.DeviceQrCode;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付码牌
@Mapper
public interface DeviceQrCodeMapper extends DaxJoinMapper<DeviceQrCode> {
}
