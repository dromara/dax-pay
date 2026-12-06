package cn.daxpay.open.channel.helipay.dao;

import cn.daxpay.open.channel.helipay.entity.HelipayKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 合利宝通道密钥配置
@Mapper
public interface HelipayKeyConfigMapper extends DaxJoinMapper<HelipayKeyConfig> {
}
