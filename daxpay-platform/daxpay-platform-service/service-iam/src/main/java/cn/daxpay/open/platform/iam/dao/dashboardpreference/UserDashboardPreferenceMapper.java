package cn.daxpay.open.platform.iam.dao.dashboardpreference;

import cn.daxpay.open.platform.iam.entity.dashboardpreference.UserDashboardPreference;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 用户工作台快捷入口偏好
///
@Mapper
public interface UserDashboardPreferenceMapper extends DaxJoinMapper<UserDashboardPreference> {

}
