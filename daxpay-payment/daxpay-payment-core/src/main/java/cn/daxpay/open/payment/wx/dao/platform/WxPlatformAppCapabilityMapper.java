package cn.daxpay.open.payment.wx.dao.platform;

import cn.daxpay.open.payment.wx.entity.platform.WxPlatformAppCapability;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 平台微信应用默认能力绑定
///
@Mapper
public interface WxPlatformAppCapabilityMapper extends DaxJoinMapper<WxPlatformAppCapability> {
}
