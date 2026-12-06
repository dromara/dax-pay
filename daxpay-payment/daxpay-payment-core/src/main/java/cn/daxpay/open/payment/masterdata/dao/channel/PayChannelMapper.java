package cn.daxpay.open.payment.masterdata.dao.channel;

import cn.daxpay.open.payment.masterdata.entity.channel.PayChannel;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付通道
///
@Mapper
public interface PayChannelMapper extends DaxJoinMapper<PayChannel> {
}