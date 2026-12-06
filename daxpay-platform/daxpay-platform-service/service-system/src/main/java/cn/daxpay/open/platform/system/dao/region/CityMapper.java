package cn.daxpay.open.platform.system.dao.region;

import cn.daxpay.open.platform.system.entity.region.City;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 城市表
///
@Mapper
public interface CityMapper extends DaxJoinMapper<City> {

}
