package cn.daxpay.open.channel.douyin.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 抖音投诉回调验签解析响应
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintCallbackParseResp` 镜像, 字段对齐。
/// 验签在主应用零 SDK 依赖, 统一由子应用完成, 本响应仅回传解析结果。
@Data
@Accessors(chain = true)
public class DouyinComplaintCallbackParseResp {

    /// 验签是否通过
    private boolean verified;

    /// 回调事件类型
    private String eventType;

    /// 回调动作类型
    private String actionType;

    /// 投诉工单ID
    private String complaintId;

    /// 抖音商户号
    private String merchantId;

    /// 事件摘要
    private String summary;
}
