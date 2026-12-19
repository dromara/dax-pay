package cn.daxpay.open.channel.vbill.client.req;

import cn.daxpay.open.channel.vbill.client.credential.VbillSdkCredential;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 随行付终端报备操作请求(子应用侧)
///
/// 供终端报备(`/register`)、注销(`/cancel`)、同步(`/sync`)共用, 凭证随请求下发。
@Data
@Accessors(chain = true)
public class VbillTerminalOperateReq {

    /// 通道调用凭证
    private VbillSdkCredential credential;

    /// 通道侧终端号(注销/同步时作为 deviceNo 上送)
    private String outTerminalNo;

    /// 随行付门店编号(storeId)
    private String storeId;

    /// 终端设备名称(devicesName)
    private String devicesName;

    /// 终端归属方(belongTo)
    private String belongTo;

    /// 终端型号(modelNo)
    private String modelNo;

    /// 终端序列号(serialNo)
    private String serialNo;
}
