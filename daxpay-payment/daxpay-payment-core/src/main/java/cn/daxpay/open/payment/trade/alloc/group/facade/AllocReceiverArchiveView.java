package cn.daxpay.open.payment.trade.alloc.group.facade;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 接收方档案只读视图
///
/// 分账组的成员资格校验与列表绑定状态展示只需识别字段, 由各通道模块门面按自身表结构填充快照。
/// 支付宝与 mock 无应用维度, [#channelAppId] 留空; 微信服务商取子商户应用 subAppId。
@Data
@Accessors(chain = true)
public class AllocReceiverArchiveView {

    /// 接收方档案主键
    private Long id;

    /// 接收方类型
    /// @see cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum
    private String receiverType;

    /// 接收方账号(通道模块实体已解密)
    private String receiverAccount;

    /// 接收方名称(通道模块实体已解密)
    private String receiverName;

    /// 绑定应用标识(无应用维度或商户类型可为空)
    private String channelAppId;

    /// 绑定状态
    /// @see cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverStatusEnum
    private String status;
}
