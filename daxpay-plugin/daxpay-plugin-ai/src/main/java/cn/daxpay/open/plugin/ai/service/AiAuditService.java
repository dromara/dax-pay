package cn.daxpay.open.plugin.ai.service;

import cn.daxpay.open.platform.capability.audit.log.param.OperateLogParam;
import cn.daxpay.open.platform.capability.audit.log.service.log.OperateLogService;
import cn.daxpay.open.platform.capability.audit.log.util.UserAgentDisplayUtil;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.common.request.context.RequestContextHolder;
import cn.daxpay.open.platform.common.spring.util.WebServletUtil;
import cn.daxpay.open.platform.core.code.WebHeaderCode;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.plugin.ai.tool.ToolCallSummary;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/// # AI 对话审计服务
///
/// AI 对话不落用户消息全文(隐私与操作日志体积考虑), 只记录消息长度与 SHA256 摘要;
/// 审计写入复用 [OperateLogService] 的脱敏队列与异步批量落库.
///
/// ## 线程纪律
/// 流式端点的完成/失败回调在异步线程执行(ThreadLocal 上下文已失效),
/// 因此用户/终端/IP/UA 必须在**请求线程**经 [#capture] 采集为上下文快照再传入.
@Slf4j
@Service
@RequiredArgsConstructor
public class AiAuditService {

    /// 操作模块标题
    private static final String LOG_TITLE = "AI对话";

    private final OperateLogService operateLogService;

    /// 在请求线程采集审计上下文(用户/终端/IP/UA/消息摘要)
    public AiAuditContext capture(String message) {
        Optional<UserDetail> user = SecurityUtil.getCurrentUser();
        String ip = Optional.ofNullable(WebServletUtil.getRequest())
                .map(JakartaServletUtil::getClientIP)
                .orElse("未知");
        UserAgent userAgent = UserAgentUtil.parse(RequestContextHolder.getHeader(WebHeaderCode.USER_AGENT));
        return new AiAuditContext(
                user.map(UserDetail::getId).orElse(null),
                user.map(UserDetail::getAccount).orElse("未知"),
                RequestContextHolder.getClientCode(),
                ip,
                Objects.isNull(userAgent) ? null : UserAgentDisplayUtil.browser(userAgent),
                Objects.isNull(userAgent) ? null : UserAgentDisplayUtil.os(userAgent),
                RequestContextHolder.getRequestUri(),
                message.length(),
                // 消息摘要取 SHA256 前 32 位, 用于排查但不可还原原文
                DigestUtil.sha256Hex(message).substring(0, 32));
    }

    /// 记录一次对话审计(同步/流式终止点调用)
    ///
    /// @param context         请求线程采集的上下文
    /// @param stream          是否流式端点
    /// @param success         是否成功
    /// @param errorMsg        失败时的错误摘要
    /// @param responseLength  本次回答正文长度(流式为累计长度)
    /// @param reasoningLength 思考过程长度(未开启展示时为 0, 只记长度不记内容)
    /// @param toolCalls       工具执行摘要(可空; 只记工具名/耗时/成败, 不记入参与返回内容)
    public void record(AiAuditContext context, boolean stream, boolean success, String errorMsg,
                       int responseLength, int reasoningLength, List<ToolCallSummary> toolCalls) {
        try {
            // 工具调用明细: 空时也记 toolCount=0, 便于区分"未走工具"与"漏记"
            List<String> toolSummaries = Objects.isNull(toolCalls)
                    ? List.of()
                    : toolCalls.stream().map(ToolCallSummary::summary).toList();
            Map<String, Object> operateReturn = new HashMap<>();
            operateReturn.put("stream", stream);
            operateReturn.put("responseLength", responseLength);
            operateReturn.put("reasoningLength", reasoningLength);
            operateReturn.put("toolCalls", toolSummaries);
            operateReturn.put("toolCount", toolSummaries.size());
            OperateLogParam param = new OperateLogParam()
                    .setTitle(LOG_TITLE)
                    .setOperateId(context.userId())
                    .setAccount(context.account())
                    .setClient(context.client())
                    .setOperateIp(context.ip())
                    .setBrowser(context.browser())
                    .setOs(context.os())
                    .setBusinessType("other")
                    .setOperateUrl(context.url())
                    .setRequestMethod("POST")
                    .setSuccess(success)
                    .setErrorMsg(errorMsg)
                    .setOperateTime(OffsetDateTime.now(ZoneOffset.UTC))
                    // 用户消息只落长度与摘要, 不落全文
                    .setOperateParam(JacksonUtil.toJson(Map.of(
                            "messageLength", context.messageLength(),
                            "messageDigest", context.messageDigest())))
                    .setOperateReturn(JacksonUtil.toJson(operateReturn));
            operateLogService.add(param);
        } catch (Exception e) {
            // 审计写入失败不影响对话主流程
            log.warn("AI 对话审计写入失败: {}", e.getMessage());
        }
    }

    /// 请求线程采集的审计上下文快照
    ///
    /// @param userId        操作人 id
    /// @param account       操作人账号
    /// @param client        身份域编码
    /// @param ip            客户端 IP
    /// @param browser       浏览器
    /// @param os            操作系统
    /// @param url           请求地址
    /// @param messageLength 用户消息长度
    /// @param messageDigest 用户消息 SHA256 前 32 位
    public record AiAuditContext(Long userId, String account, String client, String ip,
                                 String browser, String os, String url,
                                 int messageLength, String messageDigest) {
    }
}
