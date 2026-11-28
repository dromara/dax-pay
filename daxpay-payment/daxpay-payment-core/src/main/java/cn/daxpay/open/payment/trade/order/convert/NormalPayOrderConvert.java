package cn.daxpay.open.payment.trade.order.convert;

import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.result.NormalPayOrderResult;
import cn.daxpay.open.payment.trade.order.result.OrderGoodsResult;
import cn.daxpay.open.payment.unipay.param.trade.pay.GoodsDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/// # 普通支付业务单转换器(管理)
///
/// 容器(NormalPayOrder)到 Result 的两套映射:
/// - [toResult]: 列表与商户通知用, 不映射商品明细(避免 jsonb 列表撑大分页响应与通知载荷);
/// - [toDetailResult]: 订单详情用, 附带商品明细快照(goodsDetail)。
/// 详情场景的资金凭证(PayTrade)字段由 Service 层手动补充, 避免多参数源同名字段歧义
@Mapper
public interface NormalPayOrderConvert {

    NormalPayOrderConvert CONVERT = Mappers.getMapper(NormalPayOrderConvert.class);

    /// NormalPayOrder → Result (列表用, 不含商品明细与资金凭证字段)
    @Mapping(target = "goodsDetail", ignore = true)
    NormalPayOrderResult toResult(NormalPayOrder entity);

    /// NormalPayOrder → Result (详情用, 含商品明细快照)
    NormalPayOrderResult toDetailResult(NormalPayOrder entity);

    /// GoodsDetail → OrderGoodsResult (同名字段直映)
    OrderGoodsResult toGoodsResult(GoodsDetail goodsDetail);

    /// 商品明细列表映射(列表实现逐条委托 [toGoodsResult])
    List<OrderGoodsResult> toGoodsResultList(List<GoodsDetail> goodsDetail);
}
