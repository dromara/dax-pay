package cn.daxpay.open.platform.iam.dao.permission;

import cn.daxpay.open.platform.iam.entity.permission.PermCodeData;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/// # 权限码
///
@Mapper
public interface PermCodeMapper extends DaxJoinMapper<PermCodeData> {
}

