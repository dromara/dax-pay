package cn.daxpay.open.payment.merchant.result.info;

import cn.daxpay.open.platform.core.enums.merchant.MerchantStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 商户下拉选项
///
/// 供远程搜索选择器使用, 只返回识别所需的最小字段, 不包含联系方式等敏感信息。
@Data
@Accessors(chain = true)
@Schema(title = "商户下拉选项")
public class MerchantOptionResult {

    /// 商户号
    @Schema(description = "商户号")
    private String mchNo;

    /// 商户名称(全称)
    @Schema(description = "商户名称")
    private String mchName;

    /// 商户简称
    @Schema(description = "商户简称")
    private String mchShortName;

    /// 状态
    /// @see MerchantStatusEnum
    @Schema(description = "状态")
    private String status;

}
