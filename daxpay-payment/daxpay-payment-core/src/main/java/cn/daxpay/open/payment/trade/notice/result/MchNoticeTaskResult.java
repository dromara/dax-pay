package cn.daxpay.open.payment.trade.notice.result;

import cn.daxpay.open.payment.common.result.MchBaseResult;
import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.annotation.Trans;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 商户出站通知任务结果
///
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@Schema(title = "商户出站通知任务")
public class MchNoticeTaskResult extends MchBaseResult {

    @Schema(description = "应用号")
    private String appId;

    @Schema(description = "业务主键ID")
    private Long bizId;

    @Schema(description = "业务单号")
    private String bizNo;

    /// 通知事件码
    ///
    /// 经 [Trans] i18n 模式按 `enum.notice_event` 前缀翻译回填本字段（查不到词条时原样返回 code）。
    /// 注意: 仅管理端/商户端 Web 服务调用 [cn.daxpay.open.platform.common.translate.service.TransService] 进行翻译;
    /// 小程序端服务刻意不调用, 保留原始 code 供前端 `eventText`/`eventIcon` 按事件前缀翻译与配图标
    @Trans(i18n = true, i18nPrefix = "enum.notice_event")
    @Schema(description = "通知事件码")
    private String event;

    @Schema(description = "传输通道 (http/mq)")
    private String transport;

    @Schema(description = "报文格式 (system/easy_pay)")
    private String format;

    @Schema(description = "URL来源")
    private String source;

    @Schema(description = "内容策略")
    private String contentMode;

    @Schema(description = "通知内容")
    private String content;

    @Schema(description = "目标地址 (HTTP回调URL或MQ Topic名)")
    private String url;

    @Schema(description = "是否发送成功")
    private Boolean success;

    @Schema(description = "已发送次数")
    private Integer sendCount;

    @Schema(description = "延迟重试次数")
    private Integer delayCount;

    @Schema(description = "下次发送时间")
    private OffsetDateTime nextTime;

    @Schema(description = "最后发送时间")
    private OffsetDateTime latestTime;

    @Schema(description = "最近一次错误摘要")
    private String errorMsg;

    @Schema(description = "关联交易类型 normal/gateway/refund/transfer/alloc，无法定位时为空")
    private String bizType;

    /// 停止原因按当前请求语言展示，状态计算使用持久化标记。
    public String getErrorMsg() {
        return MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS.equals(errorMsg)
                ? I18nUtil.get(errorMsg)
                : errorMsg;
    }

    /// 最后一轮失败时可能还保留已执行的排期，不能再当作待重试。
    @Schema(description = "任务状态 success/retry/pending/fail")
    public String getStatus() {
        if (Boolean.TRUE.equals(success)) {
            return "success";
        }
        if (MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS.equals(errorMsg)) {
            return "fail";
        }
        if (nextTime != null && (latestTime == null || nextTime.isAfter(latestTime))) {
            return "retry";
        }
        return latestTime == null && (sendCount == null || sendCount == 0) ? "pending" : "fail";
    }
}
