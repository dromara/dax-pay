package cn.daxpay.open.payment.admin.service.notify;

import cn.daxpay.open.payment.admin.param.notify.NotifyMessageSendAdminParam;
import cn.daxpay.open.payment.admin.result.notify.NotifyEventResult;
import cn.daxpay.open.payment.common.notify.NotifyMessageFacade;
import cn.daxpay.open.platform.capability.auth.exception.RouterCheckException;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.notify.dao.message.NotifyMessageManager;
import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.enums.NotifySeverityEnum;
import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import cn.daxpay.open.platform.notify.enums.message.NotifyTargetTypeEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyManualMessageQuery;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import cn.daxpay.open.platform.notify.result.message.NotifyManualMessageResult;
import cn.daxpay.open.platform.notify.result.message.NotifyMessageRecipientResult;
import cn.daxpay.open.platform.notify.result.message.NotifySendReport;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/// 运营端手工站内消息服务
///
/// 只承担"运营发起的定向消息": 业务事件通知仍走各业务服务的 NotifyMessageFacade 调用,
/// 两者的区别是本服务写入 sender_id/sender_client, 从而在用户通知台账里可按发送人追溯.
///
/// 群发拦截: 全部商户不在此处扇出, 统一走公告的端级受众, 理由同公告模型
/// (一条操作写海量行 / 后来注册的主体看不到历史消息).
@Service
@RequiredArgsConstructor
public class NotifyMessageAdminService {

    /// 手工消息类型码(与渲染服务的手工渲染口径一致, 台账手工筛选共用)
    private static final String BIZ_TYPE_MANUAL = "manual";

    private final NotifyMessageFacade notifyMessageFacade;

    private final NotifyMessageManager messageManager;

    /// 手工发送站内消息
    ///
    /// @return 投递报告(部分投递时 [NotifySendReport#getFailReason] 带原因, 由端层转成提示文案);
    ///         实际投递 0 人时抛业务异常(手工操作必须有明确反馈, 不能像事件通知那样静默跳过)
    public NotifySendReport send(NotifyMessageSendAdminParam param) {
        NotifyTargetTypeEnum targetType = NotifyTargetTypeEnum.findByCode(param.getTargetType());
        if (targetType == null) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "error.notify.message.targetTypeUnsupported");
        }
        if (targetType != NotifyTargetTypeEnum.mchAdmin
            && targetType != NotifyTargetTypeEnum.user) {
            // 群发类收件人(商户全员/运营全员)引导走公告, 不做消息扇出
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "error.notify.message.groupSendNotSupported");
        }
        if (targetType == NotifyTargetTypeEnum.user) {
            if (CollUtil.isEmpty(param.getTargetUserIds())) {
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.notify.message.targetUsersRequired");
            }
        } else if (StrUtil.isBlank(param.getTargetNo())) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "error.notify.message.targetRequired");
        }
        if (StrUtil.isBlank(param.getTitle())) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "error.notify.message.titleRequired");
        }
        if (StrUtil.isBlank(param.getContent())) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "error.notify.message.contentRequired");
        }
        NotifyMessageSendParam sendParam = new NotifyMessageSendParam()
            .setTargetType(targetType)
            .setTargetNo(StrUtil.trimToNull(param.getTargetNo()))
            .setTargetUserIds(param.getTargetUserIds())
            .setTitleOverride(StrUtil.subPre(param.getTitle().trim(), 128))
            .setContentOverride(StrUtil.subPre(param.getContent().trim(), 1000))
            .setLinkOverride(StrUtil.subPre(StrUtil.trimToNull(param.getLink()), 255))
            .setLevelOverride(StrUtil.blankToDefault(param.getLevel(), NotifySeverityEnum.normal.getCode()))
            // 批次号: 一次发送的 N 行共享, 用户通知台账按此聚合为一行
            .setBizNo("manual:" + IdUtil.getSnowflakeNextIdStr())
            .setSenderId(SecurityUtil.getUserId())
            .setSenderClient(ClientEnum.ADMIN.getCode());
        NotifySendReport report = notifyMessageFacade.notify(sendParam);
        if (report.getDeliveredCount() == 0) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "error.notify.message.noEnabledRecipient");
        }
        return report;
    }

    /// 用户通知台账分页(按发送批次聚合)
    ///
    /// 发送端固定为 admin: 运营端的手工消息只看运营自己发的(系统事件消息无发送端概念, 不受该条件限制).
    /// bizTypeDesc 不落库, 在此把事件码转成展示名.
    public PageResult<NotifyManualMessageResult> page(PageParam pageParam, NotifyManualMessageQuery query) {
        query.setSenderClient(ClientEnum.ADMIN.getCode());
        Page<NotifyManualMessageResult> page = messageManager.pageManualGroup(pageParam, query);
        for (NotifyManualMessageResult row : page.getRecords()) {
            row.setBizTypeDesc(toBizTypeDesc(row.getBizType()));
        }
        return new PageResult<NotifyManualMessageResult>()
            .setSize(page.getSize())
            .setCurrent(page.getCurrent())
            .setTotal(page.getTotal())
            .setRecords(page.getRecords());
    }

    /// 收件人明细分页(按批次号下钻)
    ///
    /// 已撤回批次照常可查: 撤回只影响收件人侧可见性, 运营侧分母口径保持稳定.
    /// @param readState 筛选: read已读/unread未读, 为空返回全部
    public PageResult<NotifyMessageRecipientResult> recipientPage(PageParam pageParam, String bizNo, String readState) {
        Page<NotifyMessageRecipientResult> page = messageManager.pageRecipientDetail(pageParam, bizNo, readState);
        return new PageResult<NotifyMessageRecipientResult>()
            .setSize(page.getSize())
            .setCurrent(page.getCurrent())
            .setTotal(page.getTotal())
            .setRecords(page.getRecords());
    }

    /// 撤回批次(整批打撤回标记, 收件人侧随即不再可见)
    ///
    /// 校验顺序: 先判批次存在(含已删除, 按不存在处理), 再判可撤性; 重复撤回幂等(标记已置位, 再撤无副作用).
    @Transactional(rollbackFor = Exception.class)
    public void revoke(String bizNo) {
        NotifyMessage batchRow = messageManager.findAnyByBizNo(bizNo);
        if (batchRow == null) {
            throw new BizInfoException(CommonErrorCode.DATA_NOT_EXIST, "error.notify.message.batchNotExist");
        }
        if (!BIZ_TYPE_MANUAL.equals(batchRow.getBizType())
            || !ClientEnum.ADMIN.getCode().equals(batchRow.getSenderClient())) {
            throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                "error.notify.message.systemRevokeUnsupported");
        }
        messageManager.revokeByBizNo(bizNo);
    }

    /// 只读事件目录，复用站内消息台账的事件名称及现行接收对象。
    public List<NotifyEventResult> eventCatalog() {
        requireAdminClient();
        return Arrays.stream(NotifyEventEnum.values())
            .map(event -> new NotifyEventResult(event.getCode(), toBizTypeDesc(event.getCode()),
                event.getTargetType().getCode(), event.getSeverity().getCode(), event.getSource()))
            .toList();
    }

    /// 按事件码查询站内消息实际收件人。业务单号可空，不能用它作为唯一关联条件。
    public PageResult<NotifyEventResult.Delivery> eventDeliveryPage(PageParam pageParam, String eventCode,
                                                                  String bizNo, Long userId, String readState) {
        requireAdminClient();
        var event = NotifyEventEnum.findByCode(eventCode);
        if (event == null) {
            // 只允许目录中的事件，拒绝手工消息及任意前缀。
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.common.validateParams", "eventCode");
        }
        if (readState != null && !Set.of("read", "unread", "unknown").contains(readState)) {
            // 阅读状态非法
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.common.validateParams", "readState");
        }
        if (pageParam.getCurrent() < 1 || pageParam.getSize() < 1 || pageParam.getSize() > 200) {
            // 限制单页读取量，负数不可绕过分页。
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.common.validateParams", "page");
        }
        var page = messageManager.pageEventDelivery(pageParam, event, StrUtil.trimToNull(bizNo), userId, readState);
        var rows = page.getRecords().stream().map(row -> {
            String state = row.getIsRead() == null ? "unknown" : row.getIsRead() ? "read" : "unread";
            return new NotifyEventResult.Delivery(row.getId(), row.getBizNo(), row.getUserId(),
                row.getClientCode(), row.getBizCount(), row.getCreateTime(), state,
                Boolean.TRUE.equals(row.getIsRead()) ? row.getReadTime() : null, row.getRevoked());
        }).toList();
        return new PageResult<NotifyEventResult.Delivery>()
            .setCurrent(page.getCurrent()).setSize(page.getSize()).setTotal(page.getTotal()).setRecords(rows);
    }

    /// 控制器要求用户通知查看权限，服务再校验会话身份域，禁止跨端访问。
    private void requireAdminClient() {
        if (!ClientEnum.ADMIN.getCode().equals(SecurityUtil.getUser().getClientCode())) {
            throw new RouterCheckException();
        }
    }

    /// 事件码转展示名: manual→手工发送, 已收录事件→当前语言名称, 未收录→回退原码
    private String toBizTypeDesc(String bizType) {
        if (StrUtil.isBlank(bizType)) {
            return null;
        }
        if (BIZ_TYPE_MANUAL.equals(bizType)) {
            return I18nUtil.get("notify.message.manualType");
        }
        NotifyEventEnum event = NotifyEventEnum.findByCode(bizType);
        if (event == null) {
            return bizType;
        }
        return switch (event) {
            case mchEnabled -> I18nUtil.get("notify.message.eventMchEnabled");
            case mchDisabled -> I18nUtil.get("notify.message.eventMchDisabled");
            case tradeNoticeExhausted -> I18nUtil.get("notify.message.eventTradeNoticeExhausted");
            case virtualDeviceReactivated -> I18nUtil.get("notify.message.eventVirtualDeviceReactivated");
            case abnormalOrderCreatedAdmin, abnormalOrderCreatedMerchant ->
                    I18nUtil.get("notify.message.eventAbnormalOrderCreated");
            case abnormalOrderHandledMerchant -> I18nUtil.get("notify.message.eventAbnormalHandled");
            case complaintCreatedMerchant -> I18nUtil.get("notify.message.eventComplaintCreated");
            case complaintMessageAddedMerchant -> I18nUtil.get("notify.message.eventComplaintMessageAdded");
            case complaintRefundRequestedMerchant -> I18nUtil.get("notify.message.eventComplaintRefundRequested");
            case complaintNearDeadlineMerchant -> I18nUtil.get("notify.message.eventComplaintNearDeadline");
            case complaintOverdueMerchant -> I18nUtil.get("notify.message.eventComplaintOverdue");
        };
    }
}
