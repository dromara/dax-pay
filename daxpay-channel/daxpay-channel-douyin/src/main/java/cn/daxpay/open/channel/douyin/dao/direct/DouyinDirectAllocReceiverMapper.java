package cn.daxpay.open.channel.douyin.dao.direct;

import cn.daxpay.open.channel.douyin.entity.direct.DouyinDirectAllocReceiver;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 抖音直连分账接收方Mapper
///
@Mapper
public interface DouyinDirectAllocReceiverMapper extends DaxJoinMapper<DouyinDirectAllocReceiver> {
}
