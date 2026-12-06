package cn.daxpay.open.channel.vbill.dao.isv;

import cn.daxpay.open.channel.vbill.entity.isv.VbillIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 随行付通道商户绑定 Mapper
@Mapper
public interface VbillIsvChannelMerchantMapper extends DaxJoinMapper<VbillIsvChannelMerchant> {
}
