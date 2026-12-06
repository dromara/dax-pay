package cn.daxpay.open.payment.masterdata.dao.method;

import cn.daxpay.open.payment.masterdata.entity.method.PayMethod;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付方式
@Mapper
public interface PayMethodMapper extends DaxJoinMapper<PayMethod> {
}