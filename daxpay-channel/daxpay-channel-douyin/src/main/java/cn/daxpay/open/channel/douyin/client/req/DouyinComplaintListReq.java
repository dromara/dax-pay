package cn.daxpay.open.channel.douyin.client.req;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import lombok.Data;

/// # 抖音投诉列表查询请求
///
/// 与子应用 dax-pay-channel-one 的 `DouyinComplaintListReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class DouyinComplaintListReq {

    /// 同步时间窗起点日期(yyyy-MM-dd, 东八区墙钟)
    private String beginDate;

    /// 同步时间窗终点日期(yyyy-MM-dd, 东八区墙钟)
    private String endDate;

    /// 通道调用凭证
    private DouyinSdkCredential credential;
}
