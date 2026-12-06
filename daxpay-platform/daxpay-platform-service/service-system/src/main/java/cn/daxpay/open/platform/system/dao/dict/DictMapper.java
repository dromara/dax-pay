package cn.daxpay.open.platform.system.dao.dict;

import cn.daxpay.open.platform.system.entity.dict.Dict;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 字典
///
@Mapper
public interface DictMapper extends DaxJoinMapper<Dict> {

}
