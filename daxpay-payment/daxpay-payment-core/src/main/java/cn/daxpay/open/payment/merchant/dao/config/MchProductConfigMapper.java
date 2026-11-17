package cn.daxpay.open.payment.merchant.dao.config;

import cn.daxpay.open.payment.merchant.entity.config.MchProductConfig;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户支付产品授权配置 Mapper
///
@Mapper
public interface MchProductConfigMapper extends MPJBaseMapper<MchProductConfig> {
}
