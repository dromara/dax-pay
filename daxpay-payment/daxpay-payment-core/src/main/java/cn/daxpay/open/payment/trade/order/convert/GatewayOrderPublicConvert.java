package cn.daxpay.open.payment.trade.order.convert;

import cn.daxpay.open.payment.unipay.result.gateway.GatewayOrderPublicResult;
import cn.daxpay.open.payment.unipay.result.gateway.GatewayOrderResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/// # 网关订单公开结果转换(H5 侧)
///
/// 仅做契约结果到公开结果的同名映射: 两者字段一致, 差异只在时间字段是否带契约注解。
/// 资金凭证字段已含在契约结果中, 无需 Service 再补充
@Mapper
public interface GatewayOrderPublicConvert {

    GatewayOrderPublicConvert CONVERT = Mappers.getMapper(GatewayOrderPublicConvert.class);

    /// 契约结果 → H5 侧公开结果
    GatewayOrderPublicResult toPublicResult(GatewayOrderResult source);
}
