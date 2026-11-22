package cn.daxpay.open.payment.common.notify;

import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.notify.enums.message.NotifyTargetTypeEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyMessagePayload;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import cn.daxpay.open.platform.notify.result.message.NotifySendReport;
import cn.daxpay.open.platform.notify.service.message.NotifyMessageRenderService;
import cn.daxpay.open.platform.notify.service.message.NotifyMessageSendService;
import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/// 业务通知门面(业务侧唯一入口)
///
/// 一条调用完成: 收件人解析 -> 文案/跳转渲染 -> 落库 -> 事务提交后推送 SSE.
///
/// 异常策略:
/// 1. 收件人解析与渲染失败不静默吞成"0 人": 记日志并跳过(此时尚未写库, 吞掉不会污染事务),
///    但失败原因必须写入 [NotifySendReport] 带回, 手工发送等敏感调用方可给出明确反馈;
/// 2. 落库失败**不吞**: 消息与业务状态必须同生共死, 静默丢消息会让业务方误以为已通知;
/// 3. SSE 推送在事务提交后异步旁路, 失败由通知服务自吞, 不影响业务.
///
/// 调用时机: 在业务状态变更**之后**、同一事务内调用(如商户停用写完状态再发通知).
@Slf4j
@Component
@AllArgsConstructor
public class NotifyMessageFacade {

    private final NotifyRecipientResolver recipientResolver;

    private final NotifyMessageRenderService renderService;

    private final NotifyMessageSendService sendService;

    /// 发送站内消息
    ///
    /// 同时服务两种来源: ①事件驱动(event 非空, 收件人类型可省略取事件默认)
    /// ②手工定向发送(event 为空, 必须显式给 targetType 与 titleOverride/contentOverride).
    /// @param param 业务侧发送参数
    /// @return 投递报告(目标数/实际投递数/未全投原因); 事件通知可忽略, 手工发送必须读
    public NotifySendReport notify(NotifyMessageSendParam param) {
        if (param == null) {
            return NotifySendReport.ofSkipped(I18nUtil.get("notify.message.paramMissing"));
        }
        NotifyTargetTypeEnum targetType = param.getTargetType() != null
            ? param.getTargetType()
            : (param.getEvent() == null ? null : param.getEvent().getTargetType());
        if (targetType == null) {
            log.warn("站内消息未指定收件人类型, 跳过投递: bizNo={}", param.getBizNo());
            return NotifySendReport.ofSkipped(I18nUtil.get("notify.message.targetTypeMissing"));
        }
        if (param.getEvent() == null && StrUtil.isBlank(param.getTitleOverride())) {
            // 手工发送没有事件模板兜底, 缺标题等于投递一条无名消息
            log.warn("手工站内消息缺少标题, 跳过投递: targetType={}, targetNo={}",
                targetType, param.getTargetNo());
            return NotifySendReport.ofSkipped(I18nUtil.get("notify.message.titleMissing"));
        }
        String eventCode = param.getEvent() == null ? "manual" : param.getEvent().getCode();
        NotifyRecipients recipients;
        NotifyMessagePayload payload;
        try {
            recipients = recipientResolver.resolve(targetType, param.getTargetNo(), param.getTargetUserIds());
            if (recipients.isEmpty()) {
                log.warn("站内消息无可投递收件人: event={}, bizNo={}, targetNo={}",
                    eventCode, param.getBizNo(), param.getTargetNo());
                return NotifySendReport.ofSkipped(I18nUtil.get("notify.message.noRecipient"));
            }
            payload = renderService.render(param, recipients.clientCode(),
                isMerchantTarget(targetType) ? param.getTargetNo() : null);
        } catch (Exception e) {
            log.error("站内消息解析/渲染失败, 跳过本次投递: event={}, bizNo={}",
                eventCode, param.getBizNo(), e);
            return NotifySendReport.ofSkipped(
                I18nUtil.get("notify.message.renderFailed", StrUtil.blankToDefault(e.getMessage(), e.getClass().getSimpleName())));
        }
        return sendService.sendToUsers(recipients.userIds(), payload);
    }

    /// 是否商户维度收件人
    private boolean isMerchantTarget(NotifyTargetTypeEnum targetType) {
        return targetType == NotifyTargetTypeEnum.mchAdmin || targetType == NotifyTargetTypeEnum.mchAll;
    }
}
