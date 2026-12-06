package cn.daxpay.open.channel.hkrt.dao.isv;

import cn.daxpay.open.channel.hkrt.entity.isv.HkrtIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 海科融通通道商户绑定
///
@Mapper
public interface HkrtIsvChannelMerchantMapper extends DaxJoinMapper<HkrtIsvChannelMerchant> {
}
