package cn.daxpay.open.payment.merchant.dao.appinfo;

import cn.daxpay.open.payment.merchant.entity.appinfo.MchAppInfo;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户应用
///
@Mapper
public interface MchAppInfoMapper extends DaxJoinMapper<MchAppInfo> {
}
