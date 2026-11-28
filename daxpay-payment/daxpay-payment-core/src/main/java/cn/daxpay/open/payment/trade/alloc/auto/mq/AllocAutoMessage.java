package cn.daxpay.open.payment.trade.alloc.auto.mq;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/// # 自动分账任务消息
///
/// 消息体只携带原支付交易号: 任务状态、规则、分账组与幂等键均由执行侧按交易号回查任务表,
/// 避免消息体与任务表状态不一致(改期/重投后消息体不需要跟着改)。
@Data
@Accessors(chain = true)
public class AllocAutoMessage implements Serializable {

    /// 原支付资金交易号(= pay_alloc_auto_task.trade_no, 唯一索引)
    private String tradeNo;
}
