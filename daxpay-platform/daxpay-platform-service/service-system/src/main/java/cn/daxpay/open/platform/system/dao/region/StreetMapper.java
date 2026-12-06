package cn.daxpay.open.platform.system.dao.region;

import cn.daxpay.open.platform.system.entity.region.Street;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 街道表
///
@Mapper
public interface StreetMapper extends DaxJoinMapper<Street> {

}
