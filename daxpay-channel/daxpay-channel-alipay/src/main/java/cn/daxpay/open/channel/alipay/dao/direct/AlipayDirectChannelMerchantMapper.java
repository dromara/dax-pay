package cn.daxpay.open.channel.alipay.dao.direct;

import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付宝直连通道商户绑定
///
/// 支付宝直连通道商户 MyBatis-Plus Mapper，继承 DaxJoinMapper 支持多表联查。
///
@Mapper
public interface AlipayDirectChannelMerchantMapper extends DaxJoinMapper<AlipayDirectChannelMerchant> {
}
