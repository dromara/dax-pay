package cn.daxpay.open.payment.trade.complaint.entity;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import cn.daxpay.open.payment.trade.complaint.convert.ComplaintConvert;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉单
///
/// 通道客诉工单本地落地, 通道能力化投诉框架的领域主表。
/// 投诉为通道 × 投诉平台两个正交维度: channel 为实际执行同步/回复的支付通道(可为直连或聚合),
/// platform 为投诉所属官方平台(见 [ComplaintPlatformEnum])。
/// 幂等键: channel + platform + channelComplaintId; 统一状态机见 [ComplaintStatusEnum],
/// 通道原始状态保留在 channelStatus。deadline 为通道侧处理时限(支付宝 72 小时约束),
/// 由超时扫描任务置 [overdue]; 完结后 overdue 不回退(监管追溯口径)。
/// 关联订单: 投诉同步后按 outTradeNo/outOrderNo 反查 [cn.daxpay.open.payment.trade.order.entity.PayTrade] 回填 tradeNo。
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName("pay_complaint")
public class PayComplaint extends MchBaseEntity implements ToResult<ComplaintResult> {

    // ===== 身份 =====

    /// 平台投诉单号(本地生成, 全局唯一)
    private String complaintNo;

    /// 支付通道(直连或聚合, 如 alipay/wechat)
    private String channel;

    /// 投诉平台类型(支付宝/微信/抖音, 与通道解耦)
    /// @see ComplaintPlatformEnum
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String platform;

    /// 支付产品形态码(凭证组装分流用, 直连/服务商/聚合通道各有取值)
    private String product;

    /// 渠道商户号
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String channelMchNo;

    /// 渠道投诉工单ID(支付宝投诉ID/微信 complaint_id)
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private String channelComplaintId;

    // ===== 关联交易 =====

    /// 关联本地支付交易号(反查回填, 可空)
    private String tradeNo;

    /// 关联应用编号(按反查交易回填, 可空; 多应用共享通道商户时用于归属展示)
    private String appId;

    /// 投诉关联的商户侧交易号(平台上送通道的订单号)
    private String outTradeNo;

    /// 通道交易号(支付宝 trade_no/微信 transaction_id)
    private String outOrderNo;

    // ===== 投诉内容 =====

    /// 投诉涉及金额(分)
    private Long amount;

    /// 投诉类型(通道原始类型/标签)
    private String complaintType;

    /// 投诉原因摘要
    private String complaintReason;

    /// 投诉内容全文
    private String complaintContent;

    /// 投诉人名称(通道返回昵称/脱敏名)
    private String payerName;

    /// 投诉人联系方式(展示时脱敏)
    private String payerContact;

    /// 用户投诉图片资源列表(JSON 数组字符串, 微信临时URL/支付宝公网URL, 查看时经代理拉取)
    private String payerImageIds;

    /// 顾客升级/补充内容(通道返回原文)
    private String upgradeContent;

    /// 通道投诉详情链接(跳转通道后台查看完整对话)
    private String complainUrl;

    // ===== 状态 =====

    /// 统一状态
    /// @see ComplaintStatusEnum
    private String status;

    /// 通道原始状态(原文保留)
    private String channelStatus;

    /// 投诉时间(通道侧投诉发起时间)
    private OffsetDateTime complaintTime;

    /// 首响截止时间(通道未给时限时按策略声明时限推导)
    private OffsetDateTime firstReplyDeadline;

    /// 首次回复时间(本地回复或同步到商家回复时回填)
    private OffsetDateTime firstReplyTime;

    /// 首响是否已超时(扫描任务置位, 已回复则清零, 仅表达当前是否欠首响)
    private Boolean firstReplyOverdue;

    /// 通道处理时限(超时前必须响应, 无时限通道为空)
    private OffsetDateTime deadline;

    /// 是否已超时(扫描任务置位, 完结后不回退)
    private Boolean overdue;

    /// 商家侧已回复次数
    private Integer replyCount;

    /// 完结时间
    private OffsetDateTime finishTime;

    // ===== 同步快照 =====

    /// 最近一次同步的通道原始报文(JSON 字符串)
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String rawJson;

    /// 最后同步时间
    private OffsetDateTime syncTime;

    /// 转换
    @Override
    public ComplaintResult toResult() {
        return ComplaintConvert.CONVERT.toResult(this);
    }
}
