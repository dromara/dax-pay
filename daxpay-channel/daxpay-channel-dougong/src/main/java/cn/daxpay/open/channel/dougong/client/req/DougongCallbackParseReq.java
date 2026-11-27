package cn.daxpay.open.channel.dougong.client.req;

import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;
import lombok.Data;

/// # 斗拱通道回调验签解析请求(主应用侧)
///
/// 与子应用 dax-pay-channel-two 的 `DougongCallbackParseReq` 镜像, 字段对齐。
/// 主应用收到汇付异步通知后, 将验签材料透传到子应用验签(汇付 RsaUtils 验签在子应用侧)。
///
/// 斗拱异步通知官方口径为 form 表单(`resp_data=xxx&sign=xxx`), 故优先透传表单字段;
/// JSON 报文体(`{resp_data, sign}`)作为兼容保留, 二者均有值时以表单字段为准。
@Data
public class DougongCallbackParseReq {

    /// 通道调用凭证(取 dgPublicKey 用于回调验签)
    private DougongSdkCredential credential;

    /// 原始回调报文(JSON 报文体, 表单回调时为空)
    private String body;

    /// 表单回调验签原文(斗拱异步通知 `resp_data` 参数, 内层为 JSON 字符串)
    private String respData;

    /// 表单回调签名(斗拱异步通知 `sign` 参数)
    private String sign;

    /// 报文来源: form=表单参数, json=请求体(仅审计与排障用, 不参与验签)
    private String source;
}
