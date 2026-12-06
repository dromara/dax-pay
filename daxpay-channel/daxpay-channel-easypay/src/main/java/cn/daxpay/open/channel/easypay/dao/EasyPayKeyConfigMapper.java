package cn.daxpay.open.channel.easypay.dao;

import cn.daxpay.open.channel.easypay.entity.EasyPayKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 易支付通道密钥配置
@Mapper
public interface EasyPayKeyConfigMapper extends DaxJoinMapper<EasyPayKeyConfig> {
}
