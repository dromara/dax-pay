package cn.daxpay.open.platform.capability.audit.log.result;

import java.time.OffsetDateTime;

/// 移动端支付接口日志只返回定位字段，不包含请求响应原文、地址和错误堆栈。
public record UnipayApiLogSummary(String id, String mchNo, String mchName, String apiTitle,
                                  String reqId, String traceId, Boolean success, Integer errorCode,
                                  Long durationMs, OffsetDateTime operateTime) {

    public static UnipayApiLogSummary from(UnipayApiLogResult log) {
        return new UnipayApiLogSummary(String.valueOf(log.getId()), log.getMchNo(), log.getMchName(),
                log.getApiTitle(), log.getReqId(), log.getTraceId(), log.getSuccess(),
                log.getErrorCode(), log.getDurationMs(), log.getOperateTime());
    }
}
