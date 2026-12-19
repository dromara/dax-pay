package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.common.notify.NotifyMessageFacade;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.common.request.context.RequestContextHolder;
import cn.daxpay.open.platform.core.util.DateTimeUtil;
import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import cn.daxpay.open.platform.notify.enums.message.NotifyTargetTypeEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/// # 投诉站内消息通知
///
/// 统一把投诉业务事实投递给两类收件人: 商户管理员与运营端全部用户
/// (开源版无代理商体系, 不投递代理商收件人)。
/// 一个新事件同时携带商户/运营两端的跳转路径, 由通知渲染器按收件人端选择。
///
/// 调用时机: 业务状态落库后、同一事务内(与 [NotifyMessageFacade] 约定一致)。
@Slf4j
@Component
@RequiredArgsConstructor
public class ComplaintEventNotifier {

    private final NotifyMessageFacade notifyMessageFacade;

    /// 投递投诉事件(商户管理员 + 运营端全员)
    private void notifyEvent(NotifyEventEnum event, PayComplaint complaint, Map<String, Object> vars,
                             String dedupReference) {
        if (complaint == null || event == null) {
            return;
        }
        // 商户管理员
        notifyMessageFacade.notify(NotifyMessageSendParam.of(event)
                .target(NotifyTargetTypeEnum.mchAdmin, complaint.getMchNo())
                .biz(complaint.getComplaintNo(), complaint.getId())
                .setDedupReference(dedupReference)
                .setVars(vars));
        // 运营端全部用户(按投诉查看权限收窄暂未实现, 与收件人解析器 adminPerm 现状一致)
        notifyMessageFacade.notify(NotifyMessageSendParam.of(event)
                .target(NotifyTargetTypeEnum.adminAll, null)
                .biz(complaint.getComplaintNo(), complaint.getId())
                .setDedupReference(dedupReference)
                .setVars(vars));
    }

    /// 新投诉产生
    public void created(PayComplaint complaint) {
        this.notifyEvent(NotifyEventEnum.complaintCreatedMerchant, complaint, this.baseVars(complaint), null);
    }

    /// 用户追加留言
    public void messageAdded(PayComplaint complaint, Long negoId) {
        this.notifyEvent(NotifyEventEnum.complaintMessageAddedMerchant, complaint, this.baseVars(complaint), "nego:" + negoId);
    }

    /// 用户申请退款
    public void refundRequested(PayComplaint complaint) {
        this.notifyEvent(NotifyEventEnum.complaintRefundRequestedMerchant, complaint, this.baseVars(complaint), null);
    }

    /// 投诉临期(首响/完结)
    ///
    /// @param complaint    投诉单
    /// @param firstReply   true=首响时限, false=完结时限
    /// @param deadline     对应截止时间
    public void nearDeadline(PayComplaint complaint, boolean firstReply, OffsetDateTime deadline) {
        Map<String, Object> vars = this.baseVars(complaint);
        vars.put("deadlineType", this.deadlineTypeText(firstReply));
        vars.put("deadlineTime", DateTimeUtil.formatByZone(deadline, RequestContextHolder.getTimeZone()));
        this.notifyEvent(NotifyEventEnum.complaintNearDeadlineMerchant, complaint, vars,
                complaint.getComplaintNo() + (firstReply ? ":reply" : ":finish"));
    }

    /// 投诉超时(首响/完结)
    ///
    /// @param complaint  投诉单
    /// @param firstReply true=首响时限, false=完结时限
    public void overdue(PayComplaint complaint, boolean firstReply) {
        Map<String, Object> vars = this.baseVars(complaint);
        vars.put("deadlineType", this.deadlineTypeText(firstReply));
        this.notifyEvent(NotifyEventEnum.complaintOverdueMerchant, complaint, vars,
                complaint.getComplaintNo() + (firstReply ? ":reply" : ":finish"));
    }

    /// 时限类型展示文案(按当前语言)
    private String deadlineTypeText(boolean firstReply) {
        // 首次回复 / 完结处理
        return firstReply
                ? I18nUtil.get("notify.message.deadlineTypeFirstReply")
                : I18nUtil.get("notify.message.deadlineTypeFinish");
    }

    /// 基础模板变量
    private Map<String, Object> baseVars(PayComplaint complaint) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("complaintNo", complaint.getComplaintNo());
        vars.put("tradeNo", complaint.getTradeNo() == null ? "-" : complaint.getTradeNo());
        vars.put("complaintType", complaint.getComplaintType() == null
                // 未知类型
                ? I18nUtil.get("pay.error.complaint.typeUnknown")
                : complaint.getComplaintType());
        vars.put("amount", this.formatAmount(complaint.getAmount()));
        return vars;
    }

    /// 金额格式化(分 → 主单位串, 保留两位小数); 空值返回 "-"
    private String formatAmount(Long amount) {
        if (amount == null) {
            return "-";
        }
        return BigDecimal.valueOf(amount, 2).toPlainString();
    }
}
