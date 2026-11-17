package cn.daxpay.open.payment.common.notify;

import cn.daxpay.open.platform.iam.code.UserStatusEnum;

import java.util.List;

/// 站内消息收件人解析结果
///
/// 除 userId 列表外还携带端编码: 渲染跳转路径需要知道"这批收件人在哪个端",
/// 由解析过程顺便得出, 避免调用方再查一次用户表.
/// @param userIds 收件人用户ID列表(已按状态过滤)
/// @param clientCode 收件人端编码(admin/merchant; 无法判定时为空)
public record NotifyRecipients(List<Long> userIds, String clientCode) {

    /// 端编码: 运营端
    public static final String CLIENT_ADMIN = "admin";

    /// 端编码: 商户端
    public static final String CLIENT_MERCHANT = "merchant";

    /// 用户可用状态(与 iam 用户状态字典一致)
    public static final String USER_STATUS_NORMAL = UserStatusEnum.NORMAL.getCode();

    /// 空结果(没有可投递的收件人)
    public static NotifyRecipients empty(String clientCode) {
        return new NotifyRecipients(List.of(), clientCode);
    }

    /// 是否没有收件人
    public boolean isEmpty() {
        return userIds == null || userIds.isEmpty();
    }
}
