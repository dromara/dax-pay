package cn.daxpay.open.channel.vbill.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 随行付终端报备操作响应(子应用侧)
///
/// 统一承接随行付终端报备/注销/同步结果; 业务失败返回 `success=false` 与 `errorMsg`。
@Data
@Accessors(chain = true)
public class VbillTerminalOperateResp {

    /// 是否成功
    private boolean success;

    /// 随行付通道侧设备号(报备返回的 pn 或 deviceNo)
    private String deviceNo;

    /// 终端报备状态(submit / logged / error / wait)
    private String status;

    /// 失败错误信息
    private String errorMsg;
}
