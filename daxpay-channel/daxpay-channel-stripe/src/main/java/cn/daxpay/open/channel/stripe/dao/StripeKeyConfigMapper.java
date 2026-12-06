package cn.daxpay.open.channel.stripe.dao;

import cn.daxpay.open.channel.stripe.entity.StripeKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # Stripe 密钥配置
///
@Mapper
public interface StripeKeyConfigMapper extends DaxJoinMapper<StripeKeyConfig> {
}
