package cn.daxpay.open.payment.device.terminal.result;

import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.payment.merchant.entity.store.MchStoreInfo;
import cn.daxpay.open.platform.core.annotation.Trans;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

/// # 商户终端下拉选项
///
/// 供远程搜索选择器使用, 只返回识别所需的最小字段(终端/商户/门店归属与启用状态),
/// 不复用分页大结果类, 不含备注等正文信息。
@Data
@FieldNameConstants
@Accessors(chain = true)
@Schema(title = "商户终端下拉选项")
public class TerminalOptionResult {

    /// 商户终端主键(门店默认终端等以主键提交的场景使用)
    @Schema(description = "商户终端主键")
    private Long id;

    /// 商户终端编码
    @Schema(description = "商户终端编码")
    private String terminalNo;

    /// 终端名称
    @Schema(description = "终端名称")
    private String name;

    /// 商户号
    @Schema(description = "商户号")
    private String mchNo;

    /// 商户名称
    @Trans(entity = MerchantInfo.class, source = Fields.mchNo, result = MerchantInfo.Fields.mchName)
    @Schema(description = "商户名称")
    private String mchName;

    /// 绑定门店号
    @Schema(description = "绑定门店号")
    private String storeNo;

    /// 门店名称
    @Trans(entity = MchStoreInfo.class, source = Fields.storeNo, result = MchStoreInfo.Fields.storeName)
    @Schema(description = "门店名称")
    private String storeName;

    /// 是否启用
    @Schema(description = "是否启用")
    private Boolean enable;

    /// 是否门店默认终端
    @Schema(description = "是否门店默认终端")
    private Boolean defaultTerminal;

}
