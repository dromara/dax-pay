package cn.daxpay.open.platform.iam.dao.social;

import cn.daxpay.open.platform.iam.entity.social.SocialLoginConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 第三方平台登录配置 Mapper
///
@Mapper
public interface SocialLoginConfigMapper extends DaxJoinMapper<SocialLoginConfig> {
}
