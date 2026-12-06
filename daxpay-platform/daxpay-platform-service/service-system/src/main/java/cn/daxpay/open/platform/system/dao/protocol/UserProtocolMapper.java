package cn.daxpay.open.platform.system.dao.protocol;

import cn.daxpay.open.platform.system.entity.protocol.UserProtocol;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 用户协议Mapper
///
@Mapper
public interface UserProtocolMapper extends DaxJoinMapper<UserProtocol> {
}
