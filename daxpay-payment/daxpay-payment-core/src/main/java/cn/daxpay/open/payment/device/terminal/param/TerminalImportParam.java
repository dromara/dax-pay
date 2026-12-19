package cn.daxpay.open.payment.device.terminal.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 终端导入条件。商户身份从通道商户及登录上下文解析。
@Data
@Accessors(chain = true)
public class TerminalImportParam {

    @NotBlank(message = "{validation.field.channelMchNo.notBlank}")
    private String channelMchNo;

    /// 海科原设备序列号
    @Size(max = 64, message = "{validation.field.terminalNo.size}")
    private String sn;

    /// AdaPay 报送类型及费率
    private String type;
    private String feeType;

    /// 确认时必传，限定唯一上游记录和本商户的目标终端。
    @Size(max = 64, message = "{validation.field.terminalNo.size}")
    private String outTerminalNo;
    private String systemTerminalNo;
    private String importVersion;
}
