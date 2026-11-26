package cn.daxpay.open.payment.trade.notice.transport;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 商户出站通知单次发送结果
///
/// 由 [NoticeTransportSender] 返回, 引擎据此落流水与排期重试
@Data
@Accessors(chain = true)
public class NoticeSendResult {

    /// 是否业务 Ack 成功 (HTTP: 2xx + body=SUCCESS; MQ: publish 成功)
    private boolean success;

    /// HTTP 状态码（MQ 投递时可空）
    private Integer httpStatus;

    /// 错误摘要（只放状态码等摘要, 不含目标响应原文）
    private String errorMsg;

    /// 目标响应原文摘要（限 300 字, 供流水记录与运营端排查, 按端裁剪后展示）
    private String responseExcerpt;

    /// 请求摘要（便于排查）
    private String requestDigest;
}
