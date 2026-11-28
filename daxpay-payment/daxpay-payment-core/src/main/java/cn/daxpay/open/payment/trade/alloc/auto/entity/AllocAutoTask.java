package cn.daxpay.open.payment.trade.alloc.auto.entity;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 自动分账任务
///
/// 支付成功后按启用的自动分账规则建任务, 交易号唯一(部分唯一索引 uk_pay_alloc_auto_task_trade)
/// 天然保证一笔订单只建一个任务; 延迟消息可能丢失, 任务表是"应分未分"的唯一真相源,
/// 由兜底定时任务(补发/回滚/超时解冻)与人工重新执行共同驱动。
///
/// 任务只负责"是否已发起分账": 分账单创建之后的结果(成功/部分成功/失败)
/// 由分账单状态机与延迟同步推进, 任务不再跟随后续状态。
///
/// 状态取值见 [cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum]。
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("pay_alloc_auto_task")
public class AllocAutoTask extends MchBaseEntity {

    /// 交易号(关联 [cn.daxpay.open.payment.trade.order.entity.PayTrade#getTradeNo], 唯一)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String tradeNo;

    /// 通道商户号(冗余自原支付交易, 建任务后不可变更)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String channelMchNo;

    /// 命中的自动分账规则ID
    private Long ruleId;

    /// 分账组ID(冗余自规则, 规则改组不影响已建任务)
    private Long groupId;

    /// 任务状态
    /// @see cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum
    private String status;

    /// 计划执行时间(建任务时按规则延迟计算, 改期时顺延)
    private OffsetDateTime planTime;

    /// 处理完成时间(终态写入)
    private OffsetDateTime finishTime;

    /// 执行次数(每次改期累加, 超过上限放弃自动分账)
    private Integer execCount;

    /// 分账单号(发起成功后回写)
    private String allocNo;

    /// 处理说明(跳过/失败原因, 改期说明)
    private String reason;
}
