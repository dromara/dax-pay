package cn.daxpay.open.channel.mock.dao.alloc;

import cn.daxpay.open.channel.mock.entity.alloc.MockAllocReceiver;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # Mock 通道分账接收方 Mapper
///
@Mapper
public interface MockAllocReceiverMapper extends DaxJoinMapper<MockAllocReceiver> {
}
