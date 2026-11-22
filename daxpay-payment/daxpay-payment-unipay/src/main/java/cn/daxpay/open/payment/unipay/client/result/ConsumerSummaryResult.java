package cn.daxpay.open.payment.unipay.client.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 消费端汇总(「我的」页数据条)
@Data
@Accessors(chain = true)
@Schema(title = "消费端汇总")
public class ConsumerSummaryResult {

    @Schema(description = "到店门店数")
    private Integer storeCount;

    @Schema(description = "消费笔数")
    private Integer orderCount;

    @Schema(description = "累计消费(分)")
    private Long totalAmount;
}
