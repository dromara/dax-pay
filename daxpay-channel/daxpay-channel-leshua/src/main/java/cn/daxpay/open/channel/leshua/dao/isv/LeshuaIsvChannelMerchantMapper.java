package cn.daxpay.open.channel.leshua.dao.isv;

import cn.daxpay.open.channel.leshua.entity.isv.LeshuaIsvChannelMerchant;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 乐刷通道商户绑定
///
@Mapper
public interface LeshuaIsvChannelMerchantMapper extends DaxJoinMapper<LeshuaIsvChannelMerchant> {
}
