package cn.daxpay.open.channel.leshua.client.req;

import cn.daxpay.open.channel.leshua.client.credential.LeshuaSdkCredential;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 乐刷终端报备操作请求(子应用侧)
///
/// 供终端报备(`/register`)、注销(`/cancel`)、同步(`/sync`)共用, 凭证随请求下发。
@Data
@Accessors(chain = true)
public class LeshuaTerminalOperateReq {

    /// 通道调用凭证
    private LeshuaSdkCredential credential;

    /// 通道侧终端号(注销时作为 deviceId 上送)
    private String outTerminalNo;

    /// 终端类型(乐刷 newTerminalType)
    private String newTerminalType;

    /// 终端序列号(serialNum)
    private String serialNum;

    /// 行业应用名称(industryName)
    private String industryName;
}
