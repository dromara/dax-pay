package cn.daxpay.open.payment.masterdata.dao.product;

import cn.daxpay.open.payment.masterdata.entity.product.PayProductConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付产品配置
///
@Mapper
public interface PayProductConfigMapper extends DaxJoinMapper<PayProductConfig> {
}
