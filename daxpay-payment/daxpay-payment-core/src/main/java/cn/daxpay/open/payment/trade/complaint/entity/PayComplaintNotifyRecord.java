package cn.daxpay.open.payment.trade.complaint.entity;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 投诉回调记录
///
/// 通道投诉通知的接收台账: 每次回调落一行, 记录通知号/事件类型/动作类型与处理结果,
/// 供运营端排查"通知是否到达、验签是否通过、是否触发了同步任务"。与交易回调台账解耦,
/// 投诉通知通常没有交易号, 不复用 pay_callback_record。
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName("pay_complaint_notify_record")
public class PayComplaintNotifyRecord extends MchBaseEntity {

    /// 支付通道
    private String channel;

    /// 投诉平台编码
    private String platform;

    /// 支付产品形态码
    private String product;

    /// 渠道商户号
    private String channelMchNo;

    /// 通道回调通知号(微信通知 id)
    private String notifyId;

    /// 回调事件类型
    private String eventType;

    /// 回调动作类型
    private String actionType;

    /// 通道投诉单号
    private String channelComplaintId;

    /// 处理状态
    private String status;

    /// 触发的同步任务号
    private Long taskId;

    /// 失败原因
    private String errorMsg;

    /// 回调原始报文
    private String rawBody;
}
