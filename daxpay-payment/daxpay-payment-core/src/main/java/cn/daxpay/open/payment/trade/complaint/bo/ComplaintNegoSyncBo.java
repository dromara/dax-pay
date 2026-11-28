package cn.daxpay.open.payment.trade.complaint.bo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/// # 投诉协商记录同步条目 BO
///
/// 通道协商时间线上的单条留言(用户留言或商家历史回复), 同步落库幂等键为 channelNegoId。
@Data
@Accessors(chain = true)
public class ComplaintNegoSyncBo {

    /// 渠道协商记录ID(幂等键, 可空表示无渠道 ID)
    private String channelNegoId;

    /// 协商方向(见 ComplaintNegoDirectionEnum)
    private String direction;

    /// 留言内容(可空)
    private String content;

    /// 图片凭证 ID 列表(通道侧 media_id/image_id)
    private List<String> imageIds = new ArrayList<>();

    /// 图片资源 URL 列表(微信协商历史里的临时图片, 与 imageIds 二选一按通道填充)
    private List<String> imageUrls = new ArrayList<>();

    /// 协商发生时间(通道侧, 带时区偏移, 可空)
    private OffsetDateTime negoTime;
}
