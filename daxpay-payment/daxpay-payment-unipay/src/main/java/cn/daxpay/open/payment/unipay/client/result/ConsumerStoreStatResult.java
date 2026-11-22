package cn.daxpay.open.payment.unipay.client.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 消费端门店统计(「常去的店」列表项)
///
/// 门店基础信息 + 该门店下的消费聚合(lastPayTime/orderCount/totalAmount)。
@Data
@Accessors(chain = true)
@Schema(title = "消费端门店统计")
public class ConsumerStoreStatResult {

    @Schema(description = "门店号")
    private String storeNo;

    @Schema(description = "门店名称")
    private String storeName;

    @Schema(description = "门店LOGO")
    private String logoUrl;

    @Schema(description = "详细地址")
    private String address;

    /// 最近消费时间(带偏移的 ISO 时间串, 由前端按用户时区渲染)
    @Schema(description = "最近消费时间")
    private OffsetDateTime lastPayTime;

    @Schema(description = "消费笔数")
    private Integer orderCount;

    @Schema(description = "累计消费(分)")
    private Long totalAmount;
}
