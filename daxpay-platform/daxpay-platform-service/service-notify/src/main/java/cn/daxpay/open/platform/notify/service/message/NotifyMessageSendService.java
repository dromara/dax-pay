package cn.daxpay.open.platform.notify.service.message;

import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.notify.dao.message.NotifyMessageManager;
import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.param.message.NotifyMessagePayload;
import cn.daxpay.open.platform.notify.result.message.NotifySendReport;
import cn.daxpay.open.platform.notify.service.notice.NotifySseService;
import cn.daxpay.open.platform.notify.util.NotifyTxUtil;
import cn.hutool.core.collection.CollUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/// 站内消息发送服务(唯一写入口)
///
/// 职责: 把"已渲染的载荷"落成每个收件人一行, 并在事务提交后推送 SSE.
/// 收件人解析不在本服务内: 商户员工的归属是 payment 域知识, 由业务侧解析器完成后传入 userId 列表.
///
/// 事务边界: 消息行必须与业务状态变更在同一事务(否则会出现"状态改了消息没发"或反之);
/// SSE 推送严格放在 afterCommit, 避免事务回滚后前端收到不存在的消息.
@Slf4j
@Service
@AllArgsConstructor
public class NotifyMessageSendService {

    /// 单次投递收件人上限
    ///
    /// 防御性阈值: 正常业务一次通知的收件人是"某商户的全体员工"或"运营全体", 量级在个位到几十;
    /// 超过上限说明调用方把某个 ID 当成了收件人列表(如误传商户号), 截断并记错误日志, 避免一次写出海量行.
    private static final int MAX_RECIPIENTS_PER_SEND = 200;

    private final NotifyMessageManager messageManager;

    private final NotifySseService sseService;

    /// 向指定用户列表投递站内消息
    /// @param userIds 收件人用户ID列表(由业务侧收件人解析器解析)
    /// @param payload 已渲染的投递载荷
    /// @return 投递报告(目标数/实际投递数/未全投原因; 截断不再是静默降级, 由调用方决定是否提示)
    @Transactional(rollbackFor = Exception.class)
    public NotifySendReport sendToUsers(List<Long> userIds, NotifyMessagePayload payload) {
        if (CollUtil.isEmpty(userIds)) {
            // 无人可通知不算错误(如商户下没有管理员账号), 只留痕
            log.warn("站内消息无收件人, 跳过投递: event={}, targetBizNo={}",
                payload.getBizType(), payload.getBizNo());
            return NotifySendReport.ofSkipped(I18nUtil.get("notify.message.noRecipient"));
        }
        List<Long> distinct = userIds.stream().filter(Objects::nonNull).distinct().toList();
        if (distinct.isEmpty()) {
            return NotifySendReport.ofSkipped(I18nUtil.get("notify.message.noRecipient"));
        }
        final List<Long> targets;
        String failReason = null;
        if (distinct.size() > MAX_RECIPIENTS_PER_SEND) {
            log.error("站内消息收件人超出单次上限, 截断投递: event={}, 解析到 {} 人, 仅投递前 {} 人",
                payload.getBizType(), distinct.size(), MAX_RECIPIENTS_PER_SEND);
            targets = distinct.subList(0, MAX_RECIPIENTS_PER_SEND);
            failReason = I18nUtil.get("notify.message.truncated",
                distinct.size() - MAX_RECIPIENTS_PER_SEND, MAX_RECIPIENTS_PER_SEND);
        } else {
            targets = distinct;
        }
        List<NotifyMessage> rows = new ArrayList<>(targets.size());
        for (Long userId : targets) {
            rows.add(buildRow(userId, payload));
        }
        int affected = payload.isAggregate()
            ? messageManager.upsertAggregateCount(rows)
            : messageManager.saveIgnoreConflict(rows);
        // 事务提交后推送: 让在线端立即刷新未读角标与铃铛列表
        NotifyTxUtil.afterCommit(() -> targets.forEach(sseService::publishMessageCreated));
        return new NotifySendReport()
            .setTargetCount(distinct.size())
            .setDeliveredCount(affected)
            .setFailReason(failReason);
    }

    /// 组装单行消息
    private NotifyMessage buildRow(Long userId, NotifyMessagePayload payload) {
        String dedupKey = payload.getDedupBase() == null
            ? null
            : payload.getDedupBase() + ":" + userId;
        return new NotifyMessage()
            .setUserId(userId)
            .setTitle(payload.getTitle())
            .setContent(payload.getContent())
            .setSource(payload.getSource())
            .setLink(payload.getLink())
            .setIsRead(false)
            .setBizType(payload.getBizType())
            .setBizNo(payload.getBizNo())
            .setBizId(payload.getBizId())
            .setLevel(payload.getLevel())
            .setDedupKey(dedupKey)
            .setMchNo(payload.getMchNo())
            .setClientCode(payload.getClientCode())
            .setBizCount(1)
            .setSenderId(payload.getSenderId())
            .setSenderClient(payload.getSenderClient());
    }
}
