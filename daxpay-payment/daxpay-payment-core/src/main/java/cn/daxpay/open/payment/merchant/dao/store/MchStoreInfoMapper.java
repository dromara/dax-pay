package cn.daxpay.open.payment.merchant.dao.store;

import cn.daxpay.open.payment.merchant.entity.store.MchStoreInfo;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 门店信息
///
@Mapper
public interface MchStoreInfoMapper extends DaxJoinMapper<MchStoreInfo> {
}
