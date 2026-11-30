package cn.daxpay.open.payment.trade.complaint.result;

import cn.daxpay.open.platform.core.result.BaseResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉同步任务(管理)
///
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@Schema(title = "投诉同步任务")
public class ComplaintSyncTaskResult extends BaseResult {

    /// 触发方式
    @Schema(description = "触发方式")
    private String triggerType;

    /// 操作人
    @Schema(description = "操作人")
    private String operator;

    /// 商户号
    @Schema(description = "商户号")
    private String mchNo;

    /// 渠道商户号
    @Schema(description = "渠道商户号")
    private String channelMchNo;

    /// 渠道商户名称(展示补全, 商户已删除时为空)
    @Schema(description = "渠道商户名称")
    private String channelMerchantName;

    /// 支付通道
    @Schema(description = "支付通道")
    private String channel;

    /// 支付产品
    @Schema(description = "支付产品")
    private String product;

    /// 通道投诉单号(回调任务单笔回查目标)
    @Schema(description = "通道投诉单号")
    private String channelComplaintId;

    /// 同步窗口开始
    @Schema(description = "同步窗口开始")
    private OffsetDateTime windowStart;

    /// 同步窗口结束
    @Schema(description = "同步窗口结束")
    private OffsetDateTime windowEnd;

    /// 任务开始时间
    @Schema(description = "任务开始时间")
    private OffsetDateTime startTime;

    /// 任务结束时间
    @Schema(description = "任务结束时间")
    private OffsetDateTime endTime;

    /// 任务状态
    @Schema(description = "任务状态")
    private String status;

    /// 匹配到的渠道商户总数
    @Schema(description = "匹配到的渠道商户总数")
    private Integer totalCount;

    /// 成功渠道商户数
    @Schema(description = "成功渠道商户数")
    private Integer successCount;

    /// 失败渠道商户数
    @Schema(description = "失败渠道商户数")
    private Integer failCount;

    /// 跳过渠道商户数
    @Schema(description = "跳过渠道商户数")
    private Integer skipCount;

    /// 拉取投诉条数合计
    @Schema(description = "拉取投诉条数合计")
    private Integer fetchedCount;

    /// 落库投诉条数合计
    @Schema(description = "落库投诉条数合计")
    private Integer savedCount;

    /// 执行耗时(毫秒)
    @Schema(description = "执行耗时(毫秒)")
    private Long costMs;

    /// 错误信息
    @Schema(description = "错误信息")
    private String errorMsg;
}
