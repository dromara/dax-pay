package cn.daxpay.open.payment.masterdata.dao.capability;

import cn.daxpay.open.payment.masterdata.entity.capability.PayCapability;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付能力 Mapper
@Mapper
public interface PayCapabilityMapper extends DaxJoinMapper<PayCapability> {
}