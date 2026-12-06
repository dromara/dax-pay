package cn.daxpay.open.platform.iam.dao.upms;

import cn.daxpay.open.platform.iam.entity.upms.UserRole;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/// # 用户角色关系
///
@Mapper
public interface UserRoleMapper extends DaxJoinMapper<UserRole> {

    void saveAll(@Param("userRoles") List<UserRole> userRoles);

}
