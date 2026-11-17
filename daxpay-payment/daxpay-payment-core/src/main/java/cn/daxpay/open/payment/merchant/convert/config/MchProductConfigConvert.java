package cn.daxpay.open.payment.merchant.convert.config;

import cn.daxpay.open.payment.merchant.entity.config.MchProductConfig;
import cn.daxpay.open.payment.merchant.result.config.MchProductConfigResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 商户支付产品授权配置转换
///
@Mapper
public interface MchProductConfigConvert {
    MchProductConfigConvert CONVERT = Mappers.getMapper(MchProductConfigConvert.class);

    /// 实体转结果
    MchProductConfigResult toResult(MchProductConfig entity);
}
