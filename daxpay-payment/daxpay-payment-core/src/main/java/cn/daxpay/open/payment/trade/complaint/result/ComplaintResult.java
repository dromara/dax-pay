package cn.daxpay.open.payment.trade.complaint.result;

import cn.daxpay.open.payment.common.result.MchBaseResult;
import cn.daxpay.open.payment.merchant.entity.appinfo.MchAppInfo;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.core.annotation.Trans;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.time.OffsetDateTime;
import java.util.List;

/// # 投诉单(管理)
///
@EqualsAndHashCode(callSuper = true)
@Data
@FieldNameConstants
@Accessors(chain = true)
@Schema(title = "投诉单")
public class ComplaintResult extends MchBaseResult {

    /// 平台投诉单号
    @Schema(description = "平台投诉单号")
    private String complaintNo;

    /// 支付通道
    @Schema(description = "支付通道")
    private String channel;

    /// 投诉平台类型
    @Schema(description = "投诉平台类型")
    private String platform;

    /// 支付产品形态码
    @Schema(description = "支付产品形态码")
    private String product;

    /// 渠道商户号
    @Schema(description = "渠道商户号")
    private String channelMchNo;

    /// 通道商户名称(由 channelMchNo 翻译)
    @Trans(
            entity = ChannelMerchant.class,
            source = ComplaintResult.Fields.channelMchNo,
            result = ChannelMerchant.Fields.channelMerchantName)
    @Schema(description = "通道商户名称")
    private String channelMchName;

    /// 渠道投诉工单ID
    @Schema(description = "渠道投诉工单ID")
    private String channelComplaintId;

    /// 关联本地支付交易号
    @Schema(description = "关联本地支付交易号")
    private String tradeNo;

    /// 关联应用编号(按反查交易回填, 可空)
    @Schema(description = "关联应用编号")
    private String appId;

    /// 应用名称(由 appId 翻译)
    @Trans(entity = MchAppInfo.class, source = ComplaintResult.Fields.appId, result = MchAppInfo.Fields.appName)
    @Schema(description = "应用名称")
    private String appName;

    /// 商户侧交易号
    @Schema(description = "商户侧交易号(平台上送通道的订单号)")
    private String outTradeNo;

    /// 通道交易号
    @Schema(description = "通道交易号")
    private String outOrderNo;

    /// 投诉涉及金额(分)
    @Schema(description = "投诉涉及金额(分)")
    private Long amount;

    /// 关联交易金额(分, 按 tradeNo 反查支付单回填)
    @Schema(description = "关联交易金额(分)")
    private Long tradeAmount;

    /// 投诉类型
    @Schema(description = "投诉类型")
    private String complaintType;

    /// 投诉原因摘要
    @Schema(description = "投诉原因摘要")
    private String complaintReason;

    /// 投诉内容全文
    @Schema(description = "投诉内容全文")
    private String complaintContent;

    /// 投诉人名称
    @Schema(description = "投诉人名称")
    private String payerName;

    /// 投诉人联系方式(脱敏展示)
    @Schema(description = "投诉人联系方式(脱敏)")
    private String payerContact;

    /// 用户投诉图片资源列表(JSON 数组字符串)
    @Schema(description = "用户投诉图片资源列表(JSON 数组字符串)")
    private String payerImageIds;

    /// 顾客升级/补充内容
    @Schema(description = "顾客升级/补充内容")
    private String upgradeContent;

    /// 通道投诉详情链接
    @Schema(description = "通道投诉详情链接")
    private String complainUrl;

    /// 统一状态
    @Schema(description = "统一状态")
    private String status;

    /// 通道原始状态
    @Schema(description = "通道原始状态")
    private String channelStatus;

    /// 投诉时间
    @Schema(description = "投诉时间")
    private OffsetDateTime complaintTime;

    /// 首响截止时间
    @Schema(description = "首响截止时间")
    private OffsetDateTime firstReplyDeadline;

    /// 首次回复时间
    @Schema(description = "首次回复时间")
    private OffsetDateTime firstReplyTime;

    /// 首响是否已超时
    @Schema(description = "首响是否已超时")
    private Boolean firstReplyOverdue;

    /// 通道处理时限
    @Schema(description = "通道处理时限")
    private OffsetDateTime deadline;

    /// 是否已超时
    @Schema(description = "是否已超时")
    private Boolean overdue;

    /// 商家侧已回复次数
    @Schema(description = "商家侧已回复次数")
    private Integer replyCount;

    /// 完结时间
    @Schema(description = "完结时间")
    private OffsetDateTime finishTime;

    /// 最后同步时间
    @Schema(description = "最后同步时间")
    private OffsetDateTime syncTime;

    /// 当前通道+平台支持的能力集(详情接口下发, 前端按此渲染操作按钮)
    @Schema(description = "当前通道+平台支持的能力集")
    private List<String> abilities;

    /// 是否允许反馈完结(通道前置约束不满足时为 false)
    @Schema(description = "是否允许反馈完结")
    private Boolean finishable;

    /// 完结阻断原因
    @Schema(description = "完结阻断原因")
    private String finishBlockReason;

    /// 回复内容最大字数
    @Schema(description = "回复内容最大字数")
    private Integer replyMaxLength;

    /// 回复图片最大张数
    @Schema(description = "回复图片最大张数")
    private Integer replyMaxImages;
}
