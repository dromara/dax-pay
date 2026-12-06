package cn.daxpay.open.plugin.easypay.dao;

import cn.daxpay.open.plugin.easypay.entity.EasyPayConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 易支付场景配置 Mapper
///
@Mapper
public interface EasyPayConfigMapper extends DaxJoinMapper<EasyPayConfig> {
}
