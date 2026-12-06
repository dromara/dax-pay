package cn.daxpay.open.channel.alipay.dao.isv;

import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvAllocReceiver;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付宝服务商分账接收方Mapper
///
@Mapper
public interface AlipayIsvAllocReceiverMapper extends DaxJoinMapper<AlipayIsvAllocReceiver> {
}
