package cn.daxpay.open.channel.wechat.dao.direct;

import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 微信直连通道商户绑定
///
/// 微信直连通道商户 MyBatis-Plus Mapper，继承 DaxJoinMapper 支持多表联查。
///
@Mapper
public interface WechatDirectChannelMerchantMapper extends DaxJoinMapper<WechatDirectChannelMerchant> {
}
