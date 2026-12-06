package cn.daxpay.open.platform.iam.dao.user;

import cn.daxpay.open.platform.iam.entity.user.UserPasswordSecurity;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 用户密码安全信息
///
@Mapper
public interface UserPasswordSecurityMapper extends DaxJoinMapper<UserPasswordSecurity> {
}
