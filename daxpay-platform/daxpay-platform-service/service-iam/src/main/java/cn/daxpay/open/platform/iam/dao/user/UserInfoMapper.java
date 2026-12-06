package cn.daxpay.open.platform.iam.dao.user;

import cn.daxpay.open.platform.iam.entity.user.UserInfo;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 用户信息
///
@Mapper
public interface UserInfoMapper extends DaxJoinMapper<UserInfo> {

}
