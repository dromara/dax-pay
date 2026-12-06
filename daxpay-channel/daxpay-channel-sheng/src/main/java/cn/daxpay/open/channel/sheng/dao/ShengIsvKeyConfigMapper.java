package cn.daxpay.open.channel.sheng.dao;

import cn.daxpay.open.channel.sheng.entity.ShengIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 盛付通服务商密钥配置
@Mapper
public interface ShengIsvKeyConfigMapper extends DaxJoinMapper<ShengIsvKeyConfig> {
}
