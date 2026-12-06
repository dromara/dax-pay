package cn.daxpay.open.payment.merchant.dao.gateway;

import cn.daxpay.open.payment.merchant.entity.gateway.GatewayPayClientEnv;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 网关支付客户端环境配置 Mapper
@Mapper
public interface GatewayPayClientEnvMapper extends DaxJoinMapper<GatewayPayClientEnv> {
}
