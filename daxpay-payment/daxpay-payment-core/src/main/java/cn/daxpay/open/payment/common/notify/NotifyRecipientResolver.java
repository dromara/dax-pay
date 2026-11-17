package cn.daxpay.open.payment.common.notify;

import cn.daxpay.open.payment.merchant.dao.info.MerchantUserManager;
import cn.daxpay.open.platform.iam.dao.user.UserInfoManager;
import cn.daxpay.open.platform.iam.entity.user.UserInfo;
import cn.daxpay.open.platform.notify.enums.message.NotifyTargetTypeEnum;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/// 站内消息收件人解析器
///
/// 把"发给哪一类主体"展开成实际 userId 列表, 并过滤掉停用账号.
///
/// 本类刻意放在 payment 域而非 platform 的 notify 服务内:
/// service-iam 已依赖 service-notify(发邮件), service-notify 反向依赖 service-iam 会形成 Maven 循环依赖;
/// 而商户与用户的归属关系(表 mch_user)本就是 payment 域知识.
@Slf4j
@Component
@AllArgsConstructor
public class NotifyRecipientResolver {

    private final MerchantUserManager merchantUserManager;

    private final UserInfoManager userInfoManager;

    /// 解析收件人
    /// @param targetType 收件人类型
    /// @param targetNo 目标主体编号(商户号)
    /// @param explicitUserIds 显式指定的用户ID列表(收件人类型=USER 时使用)
    /// @return 已过滤可用状态的收件人
    public NotifyRecipients resolve(NotifyTargetTypeEnum targetType, String targetNo, List<Long> explicitUserIds) {
        if (targetType == null) {
            return NotifyRecipients.empty(null);
        }
        return switch (targetType) {
            case user -> resolveUsers(explicitUserIds);
            case mchAdmin -> resolveMerchant(targetNo, true);
            case mchAll -> resolveMerchant(targetNo, false);
            case adminAll, adminPerm -> resolveAdminAll(targetType, targetNo);
        };
    }

    /// 显式指定用户(仍校验账号可用性, 避免给已停用账号投递)
    private NotifyRecipients resolveUsers(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return NotifyRecipients.empty(null);
        }
        List<Long> enabledIds = userInfoManager.listEnabledIdsByIds(userIds);
        if (enabledIds.isEmpty()) {
            return NotifyRecipients.empty(null);
        }
        // 端编码决定跳转路径, 取任一可用收件人的端即可(显式指定场景下收件人端通常一致)
        String clientCode = userInfoManager.findEnabledById(enabledIds.getFirst())
            .map(UserInfo::getClientCode)
            .orElse(null);
        return new NotifyRecipients(enabledIds, clientCode);
    }

    /// 商户维度收件人(administratorOnly=true 时只取商户管理员)
    private NotifyRecipients resolveMerchant(String mchNo, boolean administratorOnly) {
        if (StrUtil.isBlank(mchNo)) {
            log.warn("商户维度站内消息缺少商户号, 跳过收件人解析");
            return NotifyRecipients.empty(NotifyRecipients.CLIENT_MERCHANT);
        }
        List<Long> bindUserIds = merchantUserManager.listUserIdsByMchNo(mchNo, administratorOnly);
        return new NotifyRecipients(filterEnabledUserIds(bindUserIds), NotifyRecipients.CLIENT_MERCHANT);
    }

    /// 运营端收件人(排除内置超管: 超管是运维账号, 不该被业务事件打扰)
    private NotifyRecipients resolveAdminAll(NotifyTargetTypeEnum targetType, String targetNo) {
        if (targetType == NotifyTargetTypeEnum.adminPerm) {
            // 按权限码收窄属 P2: 需逐用户反查角色-权限并命中缓存, 成本高于收益;
            // 一期退化为运营端全员, 只记告警留痕, 不静默扩大也不静默丢弃.
            log.warn("站内消息按权限码收窄暂未实现, 退化为运营端全员投递: permCode={}", targetNo);
        }
        List<Long> userIds = userInfoManager.listEnabledNonAdminIdsByClientCode(NotifyRecipients.CLIENT_ADMIN);
        return new NotifyRecipients(userIds, NotifyRecipients.CLIENT_ADMIN);
    }

    /// 过滤出状态正常的账号(绑定表本身不体现用户停用状态, 需回到用户表确认)
    private List<Long> filterEnabledUserIds(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return List.of();
        }
        return userInfoManager.listEnabledIdsByIds(userIds);
    }
}
