package cn.daxpay.open.payment.merchant.dao.info;

import cn.daxpay.open.payment.merchant.entity.info.MerchantUser;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MerchantUserMapper extends DaxJoinMapper<MerchantUser> {
}
