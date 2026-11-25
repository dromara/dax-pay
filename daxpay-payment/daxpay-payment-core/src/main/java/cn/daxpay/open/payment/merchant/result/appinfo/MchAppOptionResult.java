package cn.daxpay.open.payment.merchant.result.appinfo;

import cn.daxpay.open.platform.core.enums.merchant.MchAppStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 商户应用下拉选项
///
/// 供远程搜索选择器使用, 只返回识别所需的最小字段, 不复用分页大结果类。
@Data
@Accessors(chain = true)
@Schema(title = "商户应用下拉选项")
public class MchAppOptionResult {

    /// 应用号
    @Schema(description = "应用号")
    private String appId;

    /// 应用名称
    @Schema(description = "应用名称")
    private String appName;

    /// 商户号
    @Schema(description = "商户号")
    private String mchNo;

    /// 状态
    /// @see MchAppStatusEnum
    @Schema(description = "状态")
    private String status;

    /// 是否默认应用
    @Schema(description = "是否默认应用")
    private Boolean defaultApp;

}
