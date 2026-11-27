package cn.daxpay.open.payment.unipay.result.trade.pay;

import cn.daxpay.open.platform.core.enums.unipay.PayBodyTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 统一支付响应参数
///
/// 本类不携带内部数据库主键; 内部流程需要容器 ID 时走 [cn.daxpay.open.payment.trade.runtime.bo.NormalPayExecutionResult]
@Data
@Accessors(chain = true)
@Schema(title = "统一支付响应参数")
public class NormalPayResult {

    /// 商户订单号
    @Schema(description = "商户订单号")
    private String bizOrderNo;

    /// 平台业务单号(容器 orderNo)
    @Schema(description = "平台业务单号")
    private String orderNo;

    /// 资金交易号(tradeNo, 与 orderNo 独立)
    @Schema(description = "资金交易号")
    private String tradeNo;

    /// 支付状态
    @Schema(description = "支付状态")
    private String status;

    /// 资金态原始编码(PayFundStatusEnum: init/processing/success/fail/close/cancel), 排查用
    @Schema(description = "资金态原始编码")
    private String fundStatus;

    /// 支付参数体(通常用于发起支付的参数)
    @Schema(description = "支付参数体")
    private String payBody;

    /// 支付参数体类型
    /// @see PayBodyTypeEnum
    @Schema(description = "支付参数体类型")
    private String payBodyType;
}

