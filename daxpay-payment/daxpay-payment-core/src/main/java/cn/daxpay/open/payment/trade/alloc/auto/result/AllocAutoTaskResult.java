package cn.daxpay.open.payment.trade.alloc.auto.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 自动分账任务结果
///
/// [appId] 与 [statusName] 由服务层装配: 应用号按 rule_id 批量回查规则(规则已删除为空),
/// 状态名取 [cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum] 的国际化名称。
@Data
@Accessors(chain = true)
@Schema(title = "自动分账任务结果")
public class AllocAutoTaskResult {

    /// 主键
    @Schema(description = "主键")
    private Long id;

    /// 支付交易号
    @Schema(description = "支付交易号")
    private String tradeNo;

    /// 商户编号
    @Schema(description = "商户编号")
    private String mchNo;

    /// 通道商户号
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 任务状态
    /// @see cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum
    @Schema(description = "任务状态")
    private String status;

    /// 任务状态名称
    @Schema(description = "任务状态名称")
    private String statusName;

    /// 计划执行时间
    @Schema(description = "计划执行时间")
    private OffsetDateTime planTime;

    /// 处理完成时间
    @Schema(description = "处理完成时间")
    private OffsetDateTime finishTime;

    /// 执行次数
    @Schema(description = "执行次数")
    private Integer execCount;

    /// 分账单号
    @Schema(description = "分账单号")
    private String allocNo;

    /// 处理说明(跳过/失败原因)
    @Schema(description = "处理说明")
    private String reason;

    /// 更新时间
    @Schema(description = "更新时间")
    private OffsetDateTime updateTime;

    /// 应用号(按 rule_id 回查规则, 规则已删除为空)
    @Schema(description = "应用号")
    private String appId;
}
