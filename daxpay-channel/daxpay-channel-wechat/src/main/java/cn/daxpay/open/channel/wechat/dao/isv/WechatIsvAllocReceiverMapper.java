package cn.daxpay.open.channel.wechat.dao.isv;

import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvAllocReceiver;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 微信服务商分账接收方Mapper
///
@Mapper
public interface WechatIsvAllocReceiverMapper extends DaxJoinMapper<WechatIsvAllocReceiver> {
}
