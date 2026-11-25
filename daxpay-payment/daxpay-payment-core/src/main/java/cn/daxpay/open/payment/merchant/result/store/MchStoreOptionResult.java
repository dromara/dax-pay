package cn.daxpay.open.payment.merchant.result.store;

import cn.daxpay.open.platform.core.enums.merchant.StoreStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 门店下拉选项
///
/// 供远程搜索选择器使用, 只返回识别所需的最小字段, 不包含联系方式/地址等正文信息。
@Data
@Accessors(chain = true)
@Schema(title = "门店下拉选项")
public class MchStoreOptionResult {

    /// 门店号
    @Schema(description = "门店号")
    private String storeNo;

    /// 门店名称
    @Schema(description = "门店名称")
    private String storeName;

    /// 商户号
    @Schema(description = "商户号")
    private String mchNo;

    /// 状态
    /// @see StoreStatusEnum
    @Schema(description = "状态")
    private String status;

    /// 是否默认门店
    @Schema(description = "是否默认门店")
    private Boolean defaultStore;

}
