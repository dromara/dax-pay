package cn.daxpay.open.payment.masterdata.dao.provider;

import cn.daxpay.open.payment.masterdata.entity.provider.PayProviderMethod;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 渠道支付方式目录项
@Mapper
public interface PayProviderMethodMapper extends DaxJoinMapper<PayProviderMethod> {
}