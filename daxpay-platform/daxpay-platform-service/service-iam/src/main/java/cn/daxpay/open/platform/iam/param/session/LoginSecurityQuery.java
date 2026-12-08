package cn.daxpay.open.platform.iam.param.session;

import cn.daxpay.open.platform.common.mybatisplus.query.entity.SortParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 用户会话查询参数
///
/// 在线会话与登录安全合并台账的查询条件; status 支持 online/offline/locked/counting/expired。
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@Schema(title = "用户会话查询参数")
public class LoginSecurityQuery extends SortParam {

    @Schema(description = "用户名称")
    private String username;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "身份域编码")
    private String clientCode;

    @Schema(description = "状态: online-在线/offline-离线/locked-锁定中/counting-计数中/expired-已到期")
    private String status;
}
