package cn.daxpay.open.platform.iam.result.session;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 用户会话信息
///
/// 在线会话与登录安全合并台账的一行, 以用户为维度合并两侧数据:
/// 在线状态来自 Redis 会话, 安全状态来自登录/敏感操作验证失败计数; 两者相互独立, 同一账号可同时"在线 + 锁定中"。
@Data
@Accessors(chain = true)
@Schema(title = "用户会话信息")
public class LoginSecurityResult {

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "用户名称")
    private String username;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "身份域编码")
    private String clientCode;

    @Schema(description = "是否在线")
    private Boolean online;

    @Schema(description = "是否超级管理员(不允许强制下线)")
    private Boolean admin;

    @Schema(description = "会话ID(在线时有值)")
    private String sessionId;

    @Schema(description = "登录终端类型(web=PC Web端/app=移动端/elf=PC收款精灵, 旧会话为'-')")
    private String terminal;

    @Schema(description = "登录时间 (UTC)")
    private OffsetDateTime loginTime;

    @Schema(description = "安全状态: normal-正常/locked-锁定中/counting-计数中/expired-已到期")
    private String status;

    @Schema(description = "密码错误次数")
    private Integer passwordErrorCount;

    @Schema(description = "锁定结束时间 (UTC)")
    private OffsetDateTime lockTime;

    @Schema(description = "剩余锁定分钟数, 仅锁定中有值")
    private Long remainingMinutes;

    @Schema(description = "上次登录失败时间 (UTC)")
    private OffsetDateTime lastFailureTime;
}
