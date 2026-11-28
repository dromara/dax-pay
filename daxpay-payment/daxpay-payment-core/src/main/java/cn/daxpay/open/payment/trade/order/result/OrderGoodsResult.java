package cn.daxpay.open.payment.trade.order.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 订单商品明细(出参)
///
/// 下单入参 [cn.daxpay.open.payment.unipay.param.trade.pay.GoodsDetail] 的展示快照,
/// 由订单表 `goods_detail` jsonb 读取; 仅订单详情接口下发, 列表与商户通知不携带。
/// 金额单位与系统内部一致为分(Long)。
@Data
@Accessors(chain = true)
@Schema(title = "订单商品明细")
public class OrderGoodsResult {

    /// 商户侧商品编码
    @Schema(description = "商户侧商品编码")
    private String goodsId;

    /// 商品名称
    @Schema(description = "商品名称")
    private String goodsName;

    /// 商品数量
    @Schema(description = "商品数量")
    private Integer quantity;

    /// 商品单价(分)
    @Schema(description = "商品单价(分)")
    private Long unitPrice;

    /// 商品分类
    @Schema(description = "商品分类")
    private String category;

    /// 商品描述
    @Schema(description = "商品描述")
    private String description;

    /// 商品展示链接
    @Schema(description = "商品展示链接")
    private String showUrl;
}
