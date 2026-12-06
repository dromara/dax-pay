package cn.daxpay.open.payment.masterdata.dao.capability;

import cn.daxpay.open.payment.masterdata.entity.product.PayProductCapability;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付产品能力关联 Mapper
@Mapper
public interface PayProductCapabilityMapper extends DaxJoinMapper<PayProductCapability> {
}