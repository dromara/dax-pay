package cn.daxpay.open.payment.trade.runtime.service.close;

import cn.daxpay.open.payment.common.entity.MchBaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.OffsetDateTime;

/// 每笔交易仅保留一个自动重试计划。暂停后仍允许原有人工查询和关闭。
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_close_retry")
public class CloseRetry extends MchBaseEntity {
    private String tradeNo;
    private String tradeType;
    private String status;
    private OffsetDateTime firstFailureTime;
    private OffsetDateTime nextRetryTime;
    private int retryStage;
}
