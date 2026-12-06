package cn.daxpay.open.channel.fuyou.dao.isv;

import cn.daxpay.open.channel.fuyou.entity.isv.FuyouIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 富友通道商户绑定 Mapper
@Mapper
public interface FuyouIsvChannelMerchantMapper extends DaxJoinMapper<FuyouIsvChannelMerchant> {
}
