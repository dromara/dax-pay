package cn.daxpay.open.channel.wechat.client.resp;

import lombok.Data;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/// # 微信投诉协商记录响应
///
/// 与子应用 dax-pay-channel-one 的 `WechatComplaintNegoItemResp` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class WechatComplaintNegoItemResp {

    /// 渠道协商记录ID(log_id)
    private String channelNegoId;

    /// 协商方向(user/merchant, 子应用已映射)
    private String direction;

    /// 留言内容(可空)
    private String content;

    /// 图片资源 URL 列表(可空)
    private List<String> imageUrls = new ArrayList<>();

    /// 协商发生时间(带时区偏移, 可空)
    private OffsetDateTime negoTime;
}
