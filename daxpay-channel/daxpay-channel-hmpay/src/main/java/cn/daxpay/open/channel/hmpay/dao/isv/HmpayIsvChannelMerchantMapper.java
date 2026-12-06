package cn.daxpay.open.channel.hmpay.dao.isv;

import cn.daxpay.open.channel.hmpay.entity.isv.HmpayIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 河马付通道商户绑定 Mapper
@Mapper
public interface HmpayIsvChannelMerchantMapper extends DaxJoinMapper<HmpayIsvChannelMerchant> {
}
