package cn.daxpay.open.payment.unipay.client.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/// # 消费端门店信息(公开返回, 脱敏)
///
/// 供小程序「门店详情」展示, 不含 mchNo/appId 等内部字段。
/// 门店与码牌一对多, 门店维度不承载买单入口: 买单必须现场扫店内码牌,
/// 建单参数(金额模式/开票入口等)一律由所扫码牌决定, 故不返回码牌编码。
@Data
@Accessors(chain = true)
@Schema(title = "消费端门店信息")
public class ConsumerStoreResult {

    @Schema(description = "门店号")
    private String storeNo;

    @Schema(description = "门店名称")
    private String storeName;

    @Schema(description = "门店LOGO")
    private String logoUrl;

    @Schema(description = "门头照")
    private String facadeUrl;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "商户简称(展示用)")
    private String mchShortName;
}
