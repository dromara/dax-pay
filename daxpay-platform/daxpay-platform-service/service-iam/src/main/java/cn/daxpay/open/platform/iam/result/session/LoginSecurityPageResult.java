package cn.daxpay.open.platform.iam.result.session;

import cn.daxpay.open.platform.core.rest.result.PageResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 用户会话分页结果
///
@Data
@Accessors(chain = true)
@Schema(title = "用户会话分页结果")
public class LoginSecurityPageResult {

    @Schema(description = "登录锁定功能是否启用")
    private Boolean lockoutEnabled;

    @Schema(description = "分页数据")
    private PageResult<LoginSecurityResult> page;
}
