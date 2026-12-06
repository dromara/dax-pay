package cn.daxpay.open.platform.system.dao.dict;

import cn.daxpay.open.platform.system.entity.dict.DictItem;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 字典项
///
@Mapper
public interface DictItemMapper extends DaxJoinMapper<DictItem> {

}
