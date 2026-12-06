package cn.daxpay.open.platform.system.dao.protocol;

import cn.daxpay.open.platform.system.entity.protocol.UserProtocolItem;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 用户协议项管理
///
@Mapper
public interface UserProtocolItemMapper extends DaxJoinMapper<UserProtocolItem> {
}
