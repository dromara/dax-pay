package cn.daxpay.open.payment.trade.complaint.entity;

import cn.daxpay.open.payment.trade.complaint.convert.ComplaintSyncTaskConvert;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncStatusEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncTriggerEnum;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncTaskResult;
import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉同步任务
///
/// 一次同步触发对应一条任务(定时 AUTO / 运营端 MANUAL), 与 [PayComplaintSyncRecord] 构成两表执行台账:
/// 任务表记录本轮参数快照与汇总计数, 明细表记录每个渠道商户的执行结果。
///
/// 任务创建与执行分离: 手动触发只写一行任务即返回(毫秒级), 实际拉取由异步线程带分布式锁执行,
/// 锁冲突时任务直接置 [ComplaintSyncStatusEnum#SKIPPED], 执行前台可见而非静默丢失。
/// 状态取值见 [ComplaintSyncStatusEnum], 触发方式见 [ComplaintSyncTriggerEnum]。
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("pay_complaint_sync_task")
public class PayComplaintSyncTask extends MpBaseEntity implements ToResult<ComplaintSyncTaskResult> {

    /// 触发方式
    /// @see ComplaintSyncTriggerEnum
    private String triggerType;

    /// 操作人(手动触发时的登录用户名, 定时任务为空)
    private String operator;

    /// 商户号(参数快照, 空表示不按商户过滤)
    private String mchNo;

    /// 渠道商户号(参数快照, 空表示不按渠道商户过滤)
    private String channelMchNo;

    /// 支付通道(参数快照, 空表示不按通道过滤)
    private String channel;

    /// 支付产品(参数快照, 空表示不按产品过滤)
    private String product;

    /// 通道投诉单号(回调任务单笔回查目标; 空表示按窗口同步)
    private String channelComplaintId;

    /// 同步窗口开始
    private OffsetDateTime windowStart;

    /// 同步窗口结束
    private OffsetDateTime windowEnd;

    /// 任务开始时间(任务创建时刻)
    private OffsetDateTime startTime;

    /// 任务结束时间(收尾时写入)
    private OffsetDateTime endTime;

    /// 任务状态
    /// @see ComplaintSyncStatusEnum
    private String status;

    /// 匹配到的渠道商户总数
    private Integer totalCount;

    /// 成功渠道商户数
    private Integer successCount;

    /// 失败渠道商户数
    private Integer failCount;

    /// 跳过渠道商户数
    private Integer skipCount;

    /// 拉取投诉条数合计
    private Integer fetchedCount;

    /// 落库投诉条数合计
    private Integer savedCount;

    /// 执行耗时(毫秒)
    private Long costMs;

    /// 错误信息(锁冲突原因/异常摘要, 明细错误见明细表)
    private String errorMsg;

    /// 转换
    @Override
    public ComplaintSyncTaskResult toResult() {
        return ComplaintSyncTaskConvert.CONVERT.toResult(this);
    }
}
