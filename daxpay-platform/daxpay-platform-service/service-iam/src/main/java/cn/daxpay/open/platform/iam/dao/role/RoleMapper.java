package cn.daxpay.open.platform.iam.dao.role;

import cn.daxpay.open.platform.iam.entity.role.Role;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 角色
///
@Mapper
public interface RoleMapper extends DaxJoinMapper<Role> {

}
