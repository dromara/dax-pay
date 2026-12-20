package cn.daxpay.open.payment.trade.runtime.mq;

import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;

import java.time.OffsetDateTime;

/// 主动关单补查消息，按关单失败发生的时间限制投递有效期。
public record CloseRecoverySyncMessage(String tradeNo, OffsetDateTime createdAt, CloseTypeEnum channelAction) {}
