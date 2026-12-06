package cn.daxpay.open.payment.merchant.dao.channel;

import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 通道商户Mapper
///
@Mapper
public interface ChannelMerchantMapper extends DaxJoinMapper<ChannelMerchant> {
}
