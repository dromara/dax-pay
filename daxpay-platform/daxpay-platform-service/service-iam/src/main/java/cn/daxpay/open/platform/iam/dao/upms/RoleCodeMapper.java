package cn.daxpay.open.platform.iam.dao.upms;

import cn.daxpay.open.platform.iam.entity.upms.RoleCode;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleCodeMapper extends DaxJoinMapper<RoleCode> {
}
