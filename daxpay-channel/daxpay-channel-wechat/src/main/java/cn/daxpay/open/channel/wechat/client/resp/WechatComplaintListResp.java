package cn.daxpay.open.channel.wechat.client.resp;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/// # 微信投诉列表查询响应
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintListResp` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintListResp {

    /// 投诉条目列表(时间窗内全量, 子应用已分页聚合)
    private List<WechatComplaintItemResp> items = new ArrayList<>();
}
