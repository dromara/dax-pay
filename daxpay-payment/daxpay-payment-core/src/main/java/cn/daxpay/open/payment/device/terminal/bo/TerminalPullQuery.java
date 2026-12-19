package cn.daxpay.open.payment.device.terminal.bo;

/// 单次查询范围，确认绑定时携带目标外部号
public record TerminalPullQuery(String sn, String type, String feeType, String outTerminalNo) {
}
