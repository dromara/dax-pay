package cn.daxpay.open.payment.trade.alloc.auto.entity;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 自动分账规则
///
/// 配置粒度为「应用 + 通道商户」, 由部分唯一索引 uk_pay_alloc_auto_rule_app 兜底:
/// 同一应用在同一通道商户下至多一条规则, 保存走 upsert(存在则更新组/开关/延迟)。
///
/// [groupId] 只能指向该通道商户下的分账组; [delaySeconds] 为支付成功后延迟发起秒数,
/// 实际生效值取「规则值」与「通道最小间隔」的较大者(见
/// [cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy#getMinDelaySecondsAfterPay])。
///
/// 规则启用即自动打标: 下单命中启用规则时订单自动置为分账订单(冻结资金), 商户无需再手工开应用开关。
/// 运营端(admin)不装载商户上下文, insert 时必须显式 [setMchNo]。
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("pay_alloc_auto_rule")
public class AllocAutoRule extends MchBaseEntity {

    /// 应用号(与通道商户号共同构成规则唯一键, 建规则后不可变更)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String appId;

    /// 通道商户号(关联通用通道商户主表, 建规则后不可变更)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String channelMchNo;

    /// 分账组ID(须属于该通道商户)
    private Long groupId;

    /// 是否启用(关闭后该应用在该通道商户下的订单不再创建自动分账任务)
    private Boolean enabled;

    /// 延迟分账秒数(支付成功后多久发起, 0~604800)
    private Integer delaySeconds;
}
