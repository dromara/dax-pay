package cn.daxpay.open.channel.dougong.client.req;

import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;
import lombok.Data;

/// # 斗拱通道订单同步请求(主应用侧)
///
/// 与子应用 dax-pay-channel-two 的 `DougongSyncReq` 镜像, 字段对齐。
@Data
public class DougongSyncReq {

    /// 通道调用凭证
    private DougongSdkCredential credential;

    /// 原汇付支付流水号(hf_seq_id)
    private String tradeNo;

    /// 缺少汇付全局流水时，原支付请求流水与原请求日期须同时提供
    private String orgReqSeqId;

    /// 原请求日期(东八区 yyyyMMdd)
    private String orgReqDate;
}
