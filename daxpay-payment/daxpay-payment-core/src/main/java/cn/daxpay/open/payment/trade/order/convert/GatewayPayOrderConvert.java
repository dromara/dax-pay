package cn.daxpay.open.payment.trade.order.convert;

import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.result.GatewayPayOrderResult;
import cn.daxpay.open.payment.trade.order.result.OrderGoodsResult;
import cn.daxpay.open.payment.unipay.param.trade.pay.GoodsDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/// # 网关支付业务单转换(管理)
///
/// 容器(GatewayPayOrder)到 Result 的两套映射, 口径与 [NormalPayOrderConvert] 一致:
/// 列表/通知走 [toResult](不含商品明细), 订单详情走 [toDetailResult](含商品明细快照)。
/// 详情场景的资金凭证(PayTrade)字段由 Service 层手动补充
@Mapper
public interface GatewayPayOrderConvert {

    GatewayPayOrderConvert CONVERT = Mappers.getMapper(GatewayPayOrderConvert.class);

    /// GatewayPayOrder → Result (列表用, 不含商品明细与资金凭证字段)
    @Mapping(target = "goodsDetail", ignore = true)
    GatewayPayOrderResult toResult(GatewayPayOrder entity);

    /// GatewayPayOrder → Result (详情用, 含商品明细快照)
    GatewayPayOrderResult toDetailResult(GatewayPayOrder entity);

    /// GoodsDetail → OrderGoodsResult (同名字段直映)
    OrderGoodsResult toGoodsResult(GoodsDetail goodsDetail);

    /// 商品明细列表映射(列表实现逐条委托 [toGoodsResult])
    List<OrderGoodsResult> toGoodsResultList(List<GoodsDetail> goodsDetail);
}
