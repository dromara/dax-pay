package cn.daxpay.open.channel.ysep.dao;

import cn.daxpay.open.channel.ysep.entity.YsepKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 银盛通道密钥配置
@Mapper
public interface YsepKeyConfigMapper extends DaxJoinMapper<YsepKeyConfig> {
}
