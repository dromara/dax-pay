package cn.daxpay.open.payment.trade.runtime.mq;

import cn.daxpay.open.payment.trade.runtime.consumer.GatewayTimeoutConsumer;
import cn.daxpay.open.payment.trade.runtime.consumer.NormalPayTimeoutConsumer;

/// # 支付业务 Artemis 消息地址常量
///
/// 支付核心业务使用的 Artemis address 常量，地址命名遵循 kebab-case 约定。
/// Artemis 默认开启地址自动创建，无需在 broker 端预置。
///
/// 本包为共享消息契约层: 消息体与常量被 pay 侧(注册延时消息)和 close 侧(消费关单)共用,
/// 纯数据不依赖 service, 避免 pay → close 跨领域环依赖。
///
/// @see cn.daxpay.open.platform.common.artemis.service.ArtemisTemplateService
public interface PayArtemisConstants {

    /// 普通支付超时关单队列 address
    /// 下单时通过 `sendDelayAt(...)` 按订单过期时间定时投递，到期后由
    /// [NormalPayTimeoutConsumer] 消费触发自动关单。
    String NORMAL_TIMEOUT_QUEUE = "pay.normal.timeout";

    /// 普通支付付款码处理中、通道结果未知时的首分钟查单
    String NORMAL_SHORT_SYNC_QUEUE = "pay.normal.short-sync";

    /// 通道已确认关单但本地落库失败时的短周期查单。
    String CLOSE_RECOVERY_SYNC_QUEUE = "pay.close.recovery-sync";

    /// 网关支付超时关单队列 address
    /// 预下单时按容器过期时间投递，到期后由 [GatewayTimeoutConsumer] 消费。
    String GATEWAY_TIMEOUT_QUEUE = "pay.gateway.timeout";

    /// 商户出站通知发送队列 address
    /// 任务落库后 afterCommit 投递（含失败延时重试），由 [cn.daxpay.open.payment.trade.notice.consumer.MchNoticeSendConsumer] 消费。
    String MCH_NOTICE_SEND = "mch.notice.send";

    /// 转账延迟同步队列 address
    /// 转账返回处理中后延时 2 分钟投递, 由
    /// [cn.daxpay.open.payment.trade.transfer.runtime.consumer.TransferSyncConsumer] 消费触发状态同步。
    String TRANSFER_SYNC_QUEUE = "pay.transfer.sync";

    /// 分账延迟同步队列 address
    /// 分账返回处理中后延时 2 分钟投递, 由
    /// [cn.daxpay.open.payment.trade.alloc.runtime.consumer.AllocSyncConsumer] 消费触发状态同步。
    String ALLOC_SYNC_QUEUE = "pay.alloc.sync";

    /// 自动分账执行队列 address
    /// 支付成功命中启用规则建任务后, 按计划时间投递延迟消息, 由
    /// [cn.daxpay.open.payment.trade.alloc.auto.consumer.AllocAutoConsumer] 消费执行分账。
    String ALLOC_AUTO_QUEUE = "pay.alloc.auto";
}
