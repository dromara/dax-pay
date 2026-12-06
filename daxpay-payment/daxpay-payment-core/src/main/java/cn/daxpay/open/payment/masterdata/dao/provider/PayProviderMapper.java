package cn.daxpay.open.payment.masterdata.dao.provider;

import cn.daxpay.open.payment.masterdata.entity.provider.PayProvider;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付渠道
@Mapper
public interface PayProviderMapper extends DaxJoinMapper<PayProvider> {
}