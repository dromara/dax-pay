package cn.daxpay.open.channel.dougong.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 斗拱终端操作响应(子应用侧)
///
/// 与主应用 dax-pay-open 的 `DougongTerminalOperateResp` 镜像, 字段对齐。
/// 统一承接斗拱终端新增/同步/解绑结果; 业务失败返回 `success=false` 与 `errorMsg`。
@Data
@Accessors(chain = true)
public class DougongTerminalOperateResp {

    /// 是否成功
    private boolean success;

    /// 已受理或回包不完整，禁止直接重发
    private boolean pending;

    /// 汇付终端号(device_id)
    private String deviceId;

    /// 汇付终端名称(device_name)
    private String deviceName;

    /// 汇付终端绑定状态(Y=已绑定)
    private String bindStatus;

    /// 失败错误信息
    private String errorMsg;
}
