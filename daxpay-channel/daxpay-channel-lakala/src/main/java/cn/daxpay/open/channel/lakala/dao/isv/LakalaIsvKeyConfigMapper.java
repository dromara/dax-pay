package cn.daxpay.open.channel.lakala.dao.isv;

import cn.daxpay.open.channel.lakala.entity.isv.LakalaIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 拉卡拉服务商密钥配置
///
@Mapper
public interface LakalaIsvKeyConfigMapper extends DaxJoinMapper<LakalaIsvKeyConfig> {
}
