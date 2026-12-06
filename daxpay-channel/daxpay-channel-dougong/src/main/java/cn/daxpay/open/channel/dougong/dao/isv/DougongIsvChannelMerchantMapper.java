package cn.daxpay.open.channel.dougong.dao.isv;

import cn.daxpay.open.channel.dougong.entity.isv.DougongIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 斗拱通道商户绑定 Mapper
@Mapper
public interface DougongIsvChannelMerchantMapper extends DaxJoinMapper<DougongIsvChannelMerchant> {
}
