package cn.daxpay.open.channel.wechat.client.req;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import lombok.Data;

import java.time.OffsetDateTime;

/// # 微信投诉列表查询请求
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintListReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintListReq {

    /// 同步时间窗起点(带时区偏移, 含)
    private OffsetDateTime startTime;

    /// 同步时间窗终点(带时区偏移, 含)
    private OffsetDateTime endTime;

    /// 通道调用凭证
    private WechatSdkCredential credential;
}
