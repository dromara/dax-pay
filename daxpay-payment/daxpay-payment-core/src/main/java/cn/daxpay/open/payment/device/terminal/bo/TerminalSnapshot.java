package cn.daxpay.open.payment.device.terminal.bo;

/// 通道返回的终端快照，状态为 bound、cancelled 或 unknown
public record TerminalSnapshot(String outTerminalNo, String sn, String name, String type, String feeType,
                               String deviceType, String model, String merchantNo, String status) {
}
