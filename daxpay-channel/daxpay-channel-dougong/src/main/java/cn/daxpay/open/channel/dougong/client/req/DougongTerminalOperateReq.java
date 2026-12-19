package cn.daxpay.open.channel.dougong.client.req;

import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 斗拱终端操作请求(子应用侧)
///
/// 与主应用 dax-pay-open 的 `DougongTerminalOperateReq` 镜像, 字段对齐。
/// 供应终端新增(`/register`)、状态同步(`/sync`)、解绑注销(`/cancel`)共用, 凭证随请求下发。
@Data
@Accessors(chain = true)
public class DougongTerminalOperateReq {

    /// 存量查询页码
    private Integer pageNum;

    /// 存量查询每页条数
    private Integer pageSize;

    /// 主应用分配并持久化的本次操作流水号
    private String operationNo;

    /// 通道调用凭证(merchantNo 装载汇付商户号)
    private DougongSdkCredential credential;

    /// 汇付商户号(进件通过后下发)
    private String huifuId;

    /// 汇付终端号(device_id, 同步/注销时必填)
    private String deviceId;

    /// 终端名称(device_name, 新增时上送)
    private String deviceName;

    /// 解绑原因(reason, 注销时必填)
    private String reason;
}
