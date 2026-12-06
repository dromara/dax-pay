package cn.daxpay.open.payment.wx.dao.merchant;

import cn.daxpay.open.payment.wx.entity.merchant.WxMchApp;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户微信应用
///
@Mapper
public interface WxMchAppMapper extends DaxJoinMapper<WxMchApp> {
}
