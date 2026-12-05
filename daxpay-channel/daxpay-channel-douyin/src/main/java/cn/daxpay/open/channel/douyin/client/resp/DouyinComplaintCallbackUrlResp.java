package cn.daxpay.open.channel.douyin.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 抖音投诉回调地址响应(查询结果 / 页面回显共用)
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintCallbackUrlResp` 镜像(mchId/callbackUrl/updatedAt 三字段),
/// suggestUrl 为主应用侧计算值(子应用不返回), 供运维一键回填抖音商户后台。
@Data
@Accessors(chain = true)
public class DouyinComplaintCallbackUrlResp {

    /// 抖音商户号
    private String mchId;

    /// 抖音侧当前已配置的投诉回调地址(查询失败时留空)
    private String callbackUrl;

    /// 抖音侧回调地址更新时间(带时区偏移, 可空)
    private OffsetDateTime updatedAt;

    /// 平台建议的投诉回调地址(主应用按 backendBaseUrl 生成)
    private String suggestUrl;
}
