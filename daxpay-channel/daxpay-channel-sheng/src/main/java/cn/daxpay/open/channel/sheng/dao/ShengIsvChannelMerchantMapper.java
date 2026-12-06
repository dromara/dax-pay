package cn.daxpay.open.channel.sheng.dao;

import cn.daxpay.open.channel.sheng.entity.ShengIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 盛付通服务商通道商户绑定
@Mapper
public interface ShengIsvChannelMerchantMapper extends DaxJoinMapper<ShengIsvChannelMerchant> {
}
