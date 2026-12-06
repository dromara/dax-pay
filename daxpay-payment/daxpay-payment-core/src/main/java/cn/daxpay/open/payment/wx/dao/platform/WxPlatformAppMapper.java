package cn.daxpay.open.payment.wx.dao.platform;

import cn.daxpay.open.payment.wx.entity.platform.WxPlatformApp;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 平台微信应用
///
@Mapper
public interface WxPlatformAppMapper extends DaxJoinMapper<WxPlatformApp> {
}
