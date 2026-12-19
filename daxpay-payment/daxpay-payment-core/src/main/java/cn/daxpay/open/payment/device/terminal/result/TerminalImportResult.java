package cn.daxpay.open.payment.device.terminal.result;

/// # 终端导入预览。上游商户身份仅用于服务端校验。
public record TerminalImportResult(String outTerminalNo, String sn, String name, String type, String feeType,
                                   String deviceType, String model, String status, boolean duplicate,
                                   String importVersion) {}
