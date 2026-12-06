package cn.daxpay.open.channel.jeepay.dao;

import cn.daxpay.open.channel.jeepay.entity.JeepayKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # Jeepay通道密钥配置
@Mapper
public interface JeepayKeyConfigMapper extends DaxJoinMapper<JeepayKeyConfig> {
}
