package cn.daxpay.open.channel.lakala.dao.isv;

import cn.daxpay.open.channel.lakala.entity.isv.LakalaIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 拉卡拉通道商户绑定
///
@Mapper
public interface LakalaIsvChannelMerchantMapper extends DaxJoinMapper<LakalaIsvChannelMerchant> {
}
