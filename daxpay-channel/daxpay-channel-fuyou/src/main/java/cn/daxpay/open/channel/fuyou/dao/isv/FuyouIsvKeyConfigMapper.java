package cn.daxpay.open.channel.fuyou.dao.isv;

import cn.daxpay.open.channel.fuyou.entity.isv.FuyouIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 富友服务商密钥配置 Mapper
@Mapper
public interface FuyouIsvKeyConfigMapper extends DaxJoinMapper<FuyouIsvKeyConfig> {
}
