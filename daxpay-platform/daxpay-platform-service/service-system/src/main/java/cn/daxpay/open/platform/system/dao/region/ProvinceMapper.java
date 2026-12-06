package cn.daxpay.open.platform.system.dao.region;

import cn.daxpay.open.platform.system.entity.region.Province;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 省份表
///
@Mapper
public interface ProvinceMapper extends DaxJoinMapper<Province> {

}
