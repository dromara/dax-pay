package cn.daxpay.open.channel.sheng.dao;

import cn.daxpay.open.channel.sheng.entity.ShengKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 盛付通通道密钥配置
@Mapper
public interface ShengKeyConfigMapper extends DaxJoinMapper<ShengKeyConfig> {
}
