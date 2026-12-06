package cn.daxpay.open.platform.system.dao.protocol;

import cn.daxpay.open.platform.system.entity.protocol.UserProtocolVersion;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 用户协议版本Mapper
///
@Mapper
public interface UserProtocolVersionMapper extends DaxJoinMapper<UserProtocolVersion> {
}
