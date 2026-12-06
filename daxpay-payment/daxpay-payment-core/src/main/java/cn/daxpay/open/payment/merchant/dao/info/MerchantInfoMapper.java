package cn.daxpay.open.payment.merchant.dao.info;

import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户信息
///
@Mapper
public interface MerchantInfoMapper extends DaxJoinMapper<MerchantInfo> {
}
