package cn.daxpay.open.payment.merchant.dao.config;

import cn.daxpay.open.payment.merchant.entity.config.MerchantCredential;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户凭证
///
@Mapper
public interface MerchantCredentialMapper extends DaxJoinMapper<MerchantCredential> {
}
