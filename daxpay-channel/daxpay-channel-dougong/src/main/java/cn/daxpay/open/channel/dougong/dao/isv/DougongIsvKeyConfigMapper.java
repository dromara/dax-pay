package cn.daxpay.open.channel.dougong.dao.isv;

import cn.daxpay.open.channel.dougong.entity.isv.DougongIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 斗拱服务商密钥配置 Mapper
@Mapper
public interface DougongIsvKeyConfigMapper extends DaxJoinMapper<DougongIsvKeyConfig> {
}
