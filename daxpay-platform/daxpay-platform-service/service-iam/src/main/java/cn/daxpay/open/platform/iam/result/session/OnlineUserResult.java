package cn.daxpay.open.platform.iam.result.session;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 在线用户信息
///
@Data
@Accessors(chain = true)
@Schema(title = "在线用户信息")
public class OnlineUserResult {

    @Schema(description = "会话ID")
    private String sessionId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名称")
    private String username;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "身份域编码")
    private String clientCode;

    @Schema(description = "登录终端类型(web=PC Web端/app=移动端/elf=PC收款精灵, 旧会话为'-')")
    private String terminal;

    @Schema(description = "登录时间 (UTC)")
    private OffsetDateTime loginTime;

    @Schema(description = "是否超级管理员(不允许强制下线)")
    private Boolean admin;
}
