package cn.daxpay.open.plugin.ai.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// # AI 对话消息角色
///
/// 落库编码, 与前端渲染口径一致.
@Getter
@RequiredArgsConstructor
public enum AiChatMessageRoleEnum {

    /// 用户
    USER("user"),
    /// AI 助手
    ASSISTANT("assistant");

    private final String code;
}
