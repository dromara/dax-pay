package cn.daxpay.open.platform.notify.entity.message;

import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import cn.daxpay.open.platform.notify.convert.notice.NotifyNoticeConvert;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeBriefResult;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// 个人消息(定向通知)
///
/// 一条消息对应一个收件人(写入时按收件人扇出), 与公告的"广播 + 已读表"模型互补:
/// 公告用于端级范围广播(新用户可见历史), 个人消息用于带业务锚点的点对点通知(交易通知异常/账户启停等).
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("notify_message")
public class NotifyMessage extends MpBaseEntity implements ToResult<NotifyNoticeBriefResult> {

    /// 接收用户ID
    private Long userId;

    /// 标题
    private String title;

    /// 正文内容
    private String content;

    /// 业务来源模块(payment支付/device设备/system系统)
    private String source;

    /// 跳转链接(内部路由或完整http外链)
    private String link;

    /// 跳转附加参数(JSON字符串)
    private String extra;

    /// 是否已读
    @TableField("is_read")
    private Boolean isRead;

    /// 业务事件码(对应 NotifyEventEnum, 如 mch.disabled; 手工发送为 manual)
    private String bizType;

    /// 业务单号(订单号/批次号等)
    private String bizNo;

    /// 业务主键ID
    private Long bizId;

    /// 消息级别(normal普通/important重要)
    private String level;

    /// 阅读时间(is_read 置 true 时写入)
    private OffsetDateTime readTime;

    /// 幂等键(事件码:业务号:收件人ID; 聚合事件为 事件码:主体:时间窗:收件人ID)
    private String dedupKey;

    /// 归属商户号(接收方为商户时)
    private String mchNo;

    /// 接收方端(admin/merchant)
    private String clientCode;

    /// 聚合计数(同一幂等键重复投递时累加)
    private Integer bizCount;

    /// 发送人用户ID(为空表示系统自动事件; 手工发送时记操作者)
    private Long senderId;

    /// 发送人端编码(admin运营; 为空表示系统自动)
    private String senderClient;

    /// 批次撤回标记(运营整批撤回后对所有收件人隐藏, 行保留供台账追溯)
    private Boolean revoked;

    @Override
    public NotifyNoticeBriefResult toResult() {
        return NotifyNoticeConvert.CONVERT.convert(this);
    }
}
