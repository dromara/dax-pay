package cn.daxpay.open.payment.admin.result.notify;

import java.time.OffsetDateTime;

/// # 当前站内通知事件目录，仅描述默认接收规则，不代表历史实际收件人
public record NotifyEventResult(String code, String name, String targetType, String level, String source) {

    /// 一条记录只证明站内消息已落库。没有实时推送送达、设备接收或外部渠道回执。
    public record Delivery(Long id, String bizNo, Long userId, String clientCode, Integer bizCount,
                           OffsetDateTime createTime, String readState, OffsetDateTime readTime, Boolean revoked) {
    }
}
