package cn.daxpay.open.platform.iam.result.user;

import cn.daxpay.open.platform.iam.code.UserStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 用户下拉选项
///
/// 供远程搜索选择器使用, 只返回识别所需的最小字段, 不含手机号/邮箱/密码等敏感信息,
/// 也不回填角色名(选择器只做身份识别, 不做资料展示)。
@Data
@Accessors(chain = true)
@Schema(title = "用户下拉选项")
public class UserOptionResult {

    /// 用户ID(雪花主键转字符串, 防止 JS 精度丢失)
    @Schema(description = "用户ID")
    private String id;

    /// 名称
    @Schema(description = "名称")
    private String name;

    /// 登录账号
    @Schema(description = "登录账号")
    private String account;

    /// 身份域编码
    @Schema(description = "身份域编码")
    private String clientCode;

    /// 账号状态
    /// @see UserStatusEnum
    @Schema(description = "状态")
    private String status;

}
