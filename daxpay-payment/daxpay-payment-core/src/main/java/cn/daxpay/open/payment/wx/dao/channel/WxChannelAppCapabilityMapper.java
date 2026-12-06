package cn.daxpay.open.payment.wx.dao.channel;

import cn.daxpay.open.payment.wx.entity.channel.WxChannelAppCapability;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 通道商户微信应用能力绑定
///
@Mapper
public interface WxChannelAppCapabilityMapper extends DaxJoinMapper<WxChannelAppCapability> {
}
