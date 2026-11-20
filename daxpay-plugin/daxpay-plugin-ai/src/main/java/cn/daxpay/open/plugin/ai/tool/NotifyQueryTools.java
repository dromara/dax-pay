package cn.daxpay.open.plugin.ai.tool;

import cn.daxpay.open.payment.trade.notice.dao.MchNoticeRecordManager;
import cn.daxpay.open.payment.trade.notice.dao.MchNoticeTaskManager;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeRecord;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/// # 商户通知查询工具组
///
/// 商户出站通知任务与投递记录的只读点查工具, 排查商户是否收到回调时使用,
/// 线程纪律见 [AiToolGroup]。
@Slf4j
@Component
@RequiredArgsConstructor
public class NotifyQueryTools implements AiToolGroup {

    /// 通知任务最大输出条数(超过时仅展示最新前 10 条并明示总数)
    private static final int TASK_MAX_ROWS = 10;

    /// 投递记录最大输出条数(仅展示最新任务的最近 5 条)
    private static final int RECORD_MAX_ROWS = 5;

    private final MchNoticeTaskManager mchNoticeTaskManager;
    private final MchNoticeRecordManager mchNoticeRecordManager;

    /// 根据业务单号查询通知任务及最新投递记录
    @Tool(description = "根据业务单号(bizNo, 商户订单号/退款单号等)查询商户出站通知任务: 每个任务的任务ID、事件类型、传输方式、是否发送成功、发送次数、最后发送时间、错误信息, 并附最新一条任务的最近 5 条投递记录。当排查商户是否收到回调/通知发送状态时调用")
    public String queryNoticeByBizNo(
            @ToolParam(description = "业务单号 bizNo") String bizNo,
            ToolContext toolContext) {
        return AiToolCallRecorder.wrap(toolContext, "queryNoticeByBizNo", () -> {
            List<MchNoticeTask> tasks = mchNoticeTaskManager.findAllByBizNoNotTenant(bizNo);
            if (tasks.isEmpty()) {
                return "未找到业务单号为 " + bizNo + " 的通知任务。";
            }
            StringBuilder builder = new StringBuilder("业务单号 ").append(bizNo)
                    .append(" 共 ").append(tasks.size()).append(" 条通知任务:\n");
            List<MchNoticeTask> shown = tasks.size() > TASK_MAX_ROWS
                    ? tasks.subList(0, TASK_MAX_ROWS) : tasks;
            if (shown.size() < tasks.size()) {
                builder.append("(仅展示最新 ").append(shown.size()).append(" 条)\n");
            }
            for (MchNoticeTask task : shown) {
                builder.append("- 任务ID: ").append(task.getId())
                        .append(", 事件: ").append(ToolFormatSupport.text(task.getEvent()))
                        .append(", 传输方式: ").append(ToolFormatSupport.text(task.getTransport()))
                        .append(", 是否发送成功: ").append(ToolFormatSupport.bool(task.isSuccess()))
                        .append(", 发送次数: ").append(task.getSendCount() == null ? 0 : task.getSendCount())
                        .append(", 最后发送时间: ").append(ToolFormatSupport.time(task.getLatestTime()))
                        .append(", 错误信息: ").append(ToolFormatSupport.text(task.getErrorMsg()))
                        .append("\n");
            }
            // 任务按 id 倒序, 首条即最新任务; 附其投递记录帮助定位失败原因
            MchNoticeTask latest = tasks.get(0);
            List<MchNoticeRecord> records = mchNoticeRecordManager.findAllByTaskIdNotTenant(latest.getId());
            builder.append("最新任务(ID ").append(latest.getId()).append(")的投递记录");
            if (records.isEmpty()) {
                return builder.append(": 尚无投递记录。\n").toString();
            }
            builder.append("(共 ").append(records.size()).append(" 条, 展示最近 ")
                    .append(Math.min(records.size(), RECORD_MAX_ROWS)).append(" 条):\n");
            for (MchNoticeRecord record : records.stream()
                    .limit(RECORD_MAX_ROWS).toList()) {
                builder.append("- 第 ").append(record.getReqCount() == null ? "-" : record.getReqCount())
                        .append(" 次发送: ").append(record.isSuccess() ? "成功" : "失败")
                        .append(", 错误信息: ").append(ToolFormatSupport.text(record.getErrorMsg()))
                        .append(", 时间: ").append(ToolFormatSupport.time(record.getCreateTime()))
                        .append("\n");
            }
            return builder.toString();
        });
    }
}
