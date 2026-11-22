package cn.daxpay.open.payment.merchant.result.info;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 当前登录商户上下文
///
/// 仅登录态可访问的最小字段集, 供各业务页取 mchNo/mchName 等上下文,
/// 不依赖「商户资料查看」能力, 也不占用 merchant:info:view 权限码。
@Data
@Accessors(chain = true)
@Schema(title = "当前登录商户上下文")
public class MerchantContextResult {

    /// 商户号
    @Schema(description = "商户号")
    private String mchNo;

    /// 商户名称
    @Schema(description = "商户名称")
    private String mchName;

    /// 商户简称
    @Schema(description = "商户简称")
    private String mchShortName;

    /// 商户状态
    @Schema(description = "商户状态")
    private String status;

    /// 主体类型
    @Schema(description = "主体类型")
    private String subjectType;
}
