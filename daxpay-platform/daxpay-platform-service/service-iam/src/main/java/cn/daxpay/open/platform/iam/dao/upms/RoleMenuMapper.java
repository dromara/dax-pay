package cn.daxpay.open.platform.iam.dao.upms;

import cn.daxpay.open.platform.iam.entity.upms.RoleMenu;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/// # 角色权限关系
///
@Mapper
public interface RoleMenuMapper extends DaxJoinMapper<RoleMenu> {

    void saveAll(@Param("roleMenus") List<RoleMenu> roleMenus);

}
