package cn.daxpay.open.payment.trade.complaint.entity;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉回调配置
///
/// 商户维度的投诉回调开关与注册状态镜像。直连模式下按渠道商户号一行(一个微信商户号一个回调地址),
/// 服务商模式下按 商户 + 产品 一行(一个服务商一个回调地址, 覆盖其全部子商户), 此时 channelMchNo 为空。
/// enabled 只表示"是否向通道注册回调", 关闭后仍由轮询与未完结单刷新兜底, 不影响投诉数据同步。
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@TableName("pay_complaint_notify_config")
public class PayComplaintNotifyConfig extends MchBaseEntity {

    /// 支付通道
    private String channel;

    /// 投诉平台编码
    private String platform;

    /// 支付产品形态码(服务商配置据此区分直连/服务商)
    private String product;

    /// 渠道商户号(直连必填; 服务商级配置为空)
    private String channelMchNo;

    /// 是否启用回调
    private Boolean enabled;

    /// 注册到通道的投诉通知地址
    ///
    /// 关闭回调时需清空该列, 而 MyBatis-Plus 默认跳过 null 字段, 故 update 策略改为始终写入。
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String notifyUrl;

    /// 注册状态(成功/失败/未注册)
    private String registerStatus;

    /// 最近一次注册或注销时间
    private OffsetDateTime lastRegisterTime;

    /// 最近一次注册或注销失败原因
    ///
    /// 重新注册成功时需清空该列, 同 notifyUrl 恒写策略。
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String lastError;
}
