package cn.daxpay.open.payment.unipay.client.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 消费端订单信息(公开返回, 脱敏)
///
/// 订单号仅返回后 8 位(前缀掩码), 金额单位为分, 时间为带偏移的 ISO 时间串(前端按用户时区渲染)。
@Data
@Accessors(chain = true)
@Schema(title = "消费端订单信息")
public class ConsumerOrderResult {

    @Schema(description = "订单号(掩码)")
    private String orderNo;

    @Schema(description = "消费金额(分)")
    private Long amount;

    @Schema(description = "支付时间")
    private OffsetDateTime payTime;

    @Schema(description = "门店号")
    private String storeNo;

    @Schema(description = "门店名称")
    private String storeName;

    @Schema(description = "订单状态")
    private String status;
}
