package cn.daxpay.open.platform.iam.dao.social;

import cn.daxpay.open.platform.iam.entity.social.IamUserSocial;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 用户第三方账号绑定 Mapper
///
@Mapper
public interface IamUserSocialMapper extends DaxJoinMapper<IamUserSocial> {
}
