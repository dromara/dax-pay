package cn.daxpay.open.channel.douyin.client.req;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import lombok.Data;

/// # 抖音投诉回调地址请求(查询/保存共用)
///
/// 查询时 callbackUrl 不传, 保存时传平台生成的投诉回调地址。
@Data
public class DouyinComplaintCallbackUrlReq {

    /// 投诉回调地址(保存时必填)
    private String callbackUrl;

    /// 通道调用凭证
    private DouyinSdkCredential credential;
}
