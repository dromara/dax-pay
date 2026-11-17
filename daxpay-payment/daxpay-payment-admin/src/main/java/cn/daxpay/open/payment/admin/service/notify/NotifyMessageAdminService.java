package cn.daxpay.open.payment.admin.service.notify;

import cn.daxpay.open.payment.admin.param.notify.NotifyMessageSendAdminParam;
import cn.daxpay.open.payment.common.notify.NotifyMessageFacade;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.notify.dao.message.NotifyMessageManager;
import cn.daxpay.open.platform.notify.enums.NotifySeverityEnum;
import cn.daxpay.open.platform.notify.enums.message.NotifyTargetTypeEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyManualMessageQuery;
import cn.daxpay.open.platform.notify.param.message.NotifyMessageSendParam;
import cn.daxpay.open.platform.notify.result.message.NotifyManualMessageResult;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/// 运营端手工站内消息服务
///
/// 只承担"运营发起的定向消息": 业务事件通知仍走各业务服务的 NotifyMessageFacade 调用,
/// 两者的区别是本服务写入 sender_id/sender_client, 从而在已发消息台账里可按发送人追溯.
///
/// 群发拦截: 全部商户不在此处扇出, 统一走公告的端级受众, 理由同公告模型
/// (一条操作写海量行 / 后来注册的主体看不到历史消息).
@Service
@RequiredArgsConstructor
public class NotifyMessageAdminService {

    private final NotifyMessageFacade notifyMessageFacade;

    private final NotifyMessageManager messageManager;

    /// 手工发送站内消息
    ///
    /// @return 实际投递行数; 无可用收件人时抛业务异常(手工操作必须有明确反馈, 不能像事件通知那样静默跳过)
    public int send(NotifyMessageSendAdminParam param) {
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
            // 批次号: 一次发送的 N 行共享, 已发消息台账按此聚合为一行
            .setBizNo("manual:" + IdUtil.getSnowflakeNextIdStr())
            .setSenderId(SecurityUtil.getUserId())
            .setSenderClient(ClientEnum.ADMIN.getCode());
        int affected = notifyMessageFacade.notify(sendParam);
        if (affected == 0) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "error.notify.message.noEnabledRecipient");
        }
        return affected;
    }

    /// 已发消息台账分页(按发送批次聚合)
    ///
    /// 发送端固定为 admin: 运营端只能看到运营自己发的.
    public PageResult<NotifyManualMessageResult> page(PageParam pageParam, NotifyManualMessageQuery query) {
        query.setSenderClient(ClientEnum.ADMIN.getCode());
        Page<NotifyManualMessageResult> page = messageManager.pageManualGroup(pageParam, query);
        return new PageResult<NotifyManualMessageResult>()
            .setSize(page.getSize())
            .setCurrent(page.getCurrent())
            .setTotal(page.getTotal())
            .setRecords(page.getRecords());
    }
}
