package cn.daxpay.open.platform.system.dao.region;

import cn.daxpay.open.platform.system.entity.region.Area;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 区域表
///
@Mapper
public interface AreaMapper extends DaxJoinMapper<Area> {

}
