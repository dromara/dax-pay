package cn.daxpay.open.platform.system.result.config.security;

import cn.daxpay.open.platform.core.result.BaseResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 密码策略校验配置结果(匿名端点专用)
///
/// 仅供登录页/改密页等未登录场景做前端强度校验提示, 只暴露渲染校验规则必需的字段:
/// 是否启用、长度区间、四类字符要求与特殊字符集合。
///
/// 密码轮换周期、过期提醒天数、历史密码次数等策略参数不对外暴露(避免匿名调用方读取平台安全策略全貌),
/// 这些字段只经登录态接口 [PlatformPasswordPolicyConfigResult] 返回。
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@Schema(title = "密码策略校验配置结果")
public class PlatformPasswordPolicyValidateResult extends BaseResult {

    @Schema(description = "是否启用密码强度验证")
    private Boolean enabled;

    @Schema(description = "最小长度")
    private Integer minLength;

    @Schema(description = "最大长度")
    private Integer maxLength;

    @Schema(description = "是否要求包含大写字母")
    private Boolean requireUppercase;

    @Schema(description = "是否要求包含小写字母")
    private Boolean requireLowercase;

    @Schema(description = "是否要求包含数字")
    private Boolean requireDigit;

    @Schema(description = "是否要求包含特殊字符")
    private Boolean requireSpecialChar;

    @Schema(description = "特殊字符集合")
    private String specialChars;
}
