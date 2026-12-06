package cn.daxpay.open.platform.iam.dao.permission;

import cn.daxpay.open.platform.iam.entity.permission.PermMenu;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 权限配置
///
@Mapper
public interface PermMenuMapper extends DaxJoinMapper<PermMenu> {

}
