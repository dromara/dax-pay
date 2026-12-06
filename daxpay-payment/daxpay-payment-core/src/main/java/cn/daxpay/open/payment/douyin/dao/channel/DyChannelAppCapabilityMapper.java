package cn.daxpay.open.payment.douyin.dao.channel;

import cn.daxpay.open.payment.douyin.entity.channel.DyChannelAppCapability;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 通道商户抖音应用能力绑定
///
@Mapper
public interface DyChannelAppCapabilityMapper extends DaxJoinMapper<DyChannelAppCapability> {
}
