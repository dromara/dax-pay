package cn.daxpay.open.plugin.ai.tool;

import cn.daxpay.open.platform.capability.audit.log.param.LoginLogQuery;
import cn.daxpay.open.platform.capability.audit.log.param.OperateLogQuery;
import cn.daxpay.open.platform.capability.audit.log.param.UnipayApiLogQuery;
import cn.daxpay.open.platform.capability.audit.log.result.LoginLogResult;
import cn.daxpay.open.platform.capability.audit.log.result.OperateLogResult;
import cn.daxpay.open.platform.capability.audit.log.result.UnipayApiLogResult;
import cn.daxpay.open.platform.capability.audit.log.service.log.LoginLogService;
import cn.daxpay.open.platform.capability.audit.log.service.log.OperateLogService;
import cn.daxpay.open.platform.capability.audit.log.service.log.UnipayApiLogService;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/// # 审计日志查询工具组
///
/// 支付接口/操作/登录三类审计日志的只读分页查询(旁路表, 非商户租户表, 无租户上下文亦可查询);
/// 固定查第一页前 10 条, 线程纪律见 [AiToolGroup]。
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditQueryTools implements AiToolGroup {

    private final UnipayApiLogService unipayApiLogService;
    private final OperateLogService operateLogService;
    private final LoginLogService loginLogService;

    /// 查询统一支付接口审计日志
    @Tool(description = "查询统一支付接口(openapi)审计日志: 按商户号/是否成功/接口路径组合过滤, 每行含时间、接口路径、成功与否、错误码与错误信息、耗时。排查商户请求失败、接口报错时调用(只返回最新前 10 条, 会告知总数)")
    public String queryUnipayApiLog(
            @ToolParam(required = false, description = "商户号 mchNo, 不传则查全部商户") String mchNo,
            @ToolParam(required = false, description = "是否成功: true-只看成功, false-只看失败, 不传-全部") Boolean success,
            @ToolParam(required = false, description = "接口路径关键字, 如 /unipay/pay") String apiPath,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryUnipayApiLog", () -> {
            UnipayApiLogQuery query = new UnipayApiLogQuery()
                    .setMchNo(mchNo)
                    .setSuccess(success)
                    .setApiPath(apiPath);
            PageResult<UnipayApiLogResult> page = unipayApiLogService.page(new PageParam(1, 10), query);
            StringBuilder builder = pageHeader("统一支付接口日志", page);
            for (UnipayApiLogResult logItem : page.getRecords()) {
                builder.append("- ")
                        .append(ToolFormatSupport.time(logItem.getOperateTime()))
                        .append(" | 商户: ").append(ToolFormatSupport.text(logItem.getMchNo()))
                        .append(" | ").append(ToolFormatSupport.text(logItem.getApiPath()))
                        .append(" | ").append(Boolean.TRUE.equals(logItem.getSuccess()) ? "成功" : "失败");
                if (!Boolean.TRUE.equals(logItem.getSuccess())) {
                    builder.append("(").append(logItem.getErrorCode() == null ? "-" : logItem.getErrorCode())
                            .append(" ").append(ToolFormatSupport.text(logItem.getErrorMsg())).append(")");
                }
                builder.append(" | 耗时: ")
                        .append(logItem.getDurationMs() == null ? "-" : logItem.getDurationMs() + "ms")
                        .append("\n");
            }
            return builder.toString();
        });
    }

    /// 查询后台操作日志
    @Tool(description = "查询后台操作审计日志: 按操作账号/操作模块组合过滤, 每行含时间、账号、操作模块、业务类型、成功与否。排查谁在后台做了什么操作时调用(只返回最新前 10 条, 会告知总数)")
    public String queryOperateLog(
            @ToolParam(required = false, description = "操作人员账号, 不传则查全部") String account,
            @ToolParam(required = false, description = "操作模块标题, 如 商户管理") String title,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryOperateLog", () -> {
            OperateLogQuery query = new OperateLogQuery()
                    .setAccount(account)
                    .setTitle(title);
            PageResult<OperateLogResult> page = operateLogService.page(new PageParam(1, 10), query);
            StringBuilder builder = pageHeader("操作日志", page);
            for (OperateLogResult logItem : page.getRecords()) {
                builder.append("- ")
                        .append(ToolFormatSupport.time(logItem.getOperateTime()))
                        .append(" | 账号: ").append(ToolFormatSupport.text(logItem.getAccount()))
                        .append(" | ").append(ToolFormatSupport.text(logItem.getTitle()))
                        .append(" | 类型: ").append(ToolFormatSupport.text(logItem.getBusinessType()))
                        .append(" | ").append(Boolean.TRUE.equals(logItem.getSuccess()) ? "成功" : "失败");
                if (!Boolean.TRUE.equals(logItem.getSuccess())) {
                    builder.append("(").append(ToolFormatSupport.text(logItem.getErrorMsg())).append(")");
                }
                builder.append("\n");
            }
            return builder.toString();
        });
    }

    /// 查询登录日志
    @Tool(description = "查询登录审计日志: 按登录账号/登录成功状态过滤, 每行含时间、账号、成功与否、登录终端、IP、登录地点。排查账号登录失败/异地登录时调用(只返回最新前 10 条, 会告知总数)")
    public String queryLoginLog(
            @ToolParam(required = false, description = "登录账号, 不传则查全部") String account,
            @ToolParam(required = false, description = "登录成功状态: true-只看成功, false-只看失败, 不传-全部") Boolean login,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryLoginLog", () -> {
            LoginLogQuery query = new LoginLogQuery()
                    .setAccount(account)
                    .setLogin(login);
            PageResult<LoginLogResult> page = loginLogService.page(new PageParam(1, 10), query);
            StringBuilder builder = pageHeader("登录日志", page);
            for (LoginLogResult logItem : page.getRecords()) {
                builder.append("- ")
                        .append(ToolFormatSupport.time(logItem.getLoginTime()))
                        .append(" | 账号: ").append(ToolFormatSupport.text(logItem.getAccount()))
                        .append(" | ").append(Boolean.TRUE.equals(logItem.getLogin()) ? "登录成功" : "登录失败")
                        .append(" | 终端: ").append(ToolFormatSupport.text(logItem.getClient()))
                        .append(" | IP: ").append(ToolFormatSupport.text(logItem.getIp()))
                        .append(" | ").append(ToolFormatSupport.text(logItem.getLoginLocation()))
                        .append("\n");
            }
            return builder.toString();
        });
    }

    /// 分页结果公共头部: 共 N 条 + 截断说明
    private static StringBuilder pageHeader(String label, PageResult<?> page) {
        StringBuilder builder = new StringBuilder(label).append("(最新在前): 共 ")
                .append(page.getTotal())
                .append(" 条");
        if (page.getTotal() > page.getRecords().size()) {
            builder.append(", 仅展示最新 ").append(page.getRecords().size()).append(" 条");
        }
        return builder.append("\n");
    }
}
