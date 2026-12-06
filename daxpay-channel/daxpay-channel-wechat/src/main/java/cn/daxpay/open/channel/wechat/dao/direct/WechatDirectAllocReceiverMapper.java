package cn.daxpay.open.channel.wechat.dao.direct;

import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectAllocReceiver;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 微信直连分账接收方Mapper
///
@Mapper
public interface WechatDirectAllocReceiverMapper extends DaxJoinMapper<WechatDirectAllocReceiver> {
}
