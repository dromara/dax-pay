package cn.daxpay.open.channel.mock.dao.isv;

import cn.daxpay.open.channel.mock.entity.isv.MockIsvInfo;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # Mock 模拟服务商信息
///
@Mapper
public interface MockIsvInfoMapper extends DaxJoinMapper<MockIsvInfo> {
}
