package cn.daxpay.open.payment.trade.complaint.entity;

import cn.daxpay.open.payment.trade.complaint.convert.ComplaintSyncRecordConvert;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncRecordStatusEnum;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintSyncRecordResult;
import cn.daxpay.open.platform.common.mybatisplus.base.MpBaseEntity;
import cn.daxpay.open.platform.common.mybatisplus.function.ToResult;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 投诉同步明细
///
/// 一轮同步 × 一个渠道商户一条, 由 [PayComplaintSyncTask] 的任务ID关联。
/// 失败明细保留异常 message 原文(截断 500 字符), 供运营端定位并按其重试(重试会新建 MANUAL 任务)。
/// 状态取值见 [ComplaintSyncRecordStatusEnum]。
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("pay_complaint_sync_record")
public class PayComplaintSyncRecord extends MpBaseEntity implements ToResult<ComplaintSyncRecordResult> {

    /// 所属同步任务ID
    private Long taskId;

    /// 商户号
    private String mchNo;

    /// 渠道商户号
    private String channelMchNo;

    /// 支付通道(由产品推导)
    private String channel;

    /// 支付产品
    private String product;

    /// 明细状态
    /// @see ComplaintSyncRecordStatusEnum
    private String status;

    /// 拉取投诉条数
    private Integer fetchedCount;

    /// 落库投诉条数
    private Integer savedCount;

    /// 执行耗时(毫秒)
    private Long costMs;

    /// 错误信息(异常 message 原文截断 500 字符)
    private String errorMsg;

    /// 转换
    @Override
    public ComplaintSyncRecordResult toResult() {
        return ComplaintSyncRecordConvert.CONVERT.toResult(this);
    }
}
