package cn.daxpay.open.platform.iam.dao.passkey;

import cn.daxpay.open.platform.iam.entity.passkey.UserPasskey;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 用户通行密钥 Mapper
///
@Mapper
public interface UserPasskeyMapper extends DaxJoinMapper<UserPasskey> {
}
