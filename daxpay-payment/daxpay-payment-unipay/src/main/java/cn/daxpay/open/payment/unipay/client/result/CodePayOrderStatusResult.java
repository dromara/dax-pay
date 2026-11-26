package cn.daxpay.open.payment.unipay.client.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 码牌订单状态(公开脱敏)
///
/// 匿名轮询接口只返回页面判定与展示必需字段: 状态(成功/失败/关闭/超时)。
/// 金额/标题等业务明细不返回, 防按订单号探测他人交易信息。
@Data
@Accessors(chain = true)
@Schema(title = "码牌订单状态")
public class CodePayOrderStatusResult {

    @Schema(description = "平台业务单号")
    private String orderNo;

    /// @see cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum
    @Schema(description = "订单状态")
    private String status;
}
