package cn.daxpay.open.channel.douyin.client.resp;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/// # 抖音投诉列表查询响应
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintListResp` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
@Accessors(chain = true)
public class DouyinComplaintListResp {

    /// 本时间窗投诉总数(子应用统计值, 可空)
    private Integer total;

    /// 投诉条目列表
    private List<DouyinComplaintItemResp> items = new ArrayList<>();
}
