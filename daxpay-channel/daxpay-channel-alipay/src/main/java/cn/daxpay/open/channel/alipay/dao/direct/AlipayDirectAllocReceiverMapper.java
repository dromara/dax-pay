package cn.daxpay.open.channel.alipay.dao.direct;

import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAllocReceiver;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付宝直连分账接收方Mapper
///
@Mapper
public interface AlipayDirectAllocReceiverMapper extends DaxJoinMapper<AlipayDirectAllocReceiver> {
}
