package cn.daxpay.open.payment.common.check.channel;

import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 通道商户检查引用(轻量快照)
///
/// 检查器批量入参的行级数据快照, 只携带判定所需字段, 与主实体解耦,
/// 避免检查器直接依赖 [ChannelMerchant] 全量字段。
/// `product` 与通道模块单射(一个产品只归属一个通道模块), 据此路由到对应检查器。
@Data
@Accessors(chain = true)
public class ChannelMerchantRef {

    /// 通道商户 ID(mch_channel_merchant 主键, 检查结果 Map 的 key)
    private Long id;

    /// 所属平台商户号
    private String mchNo;

    /// 通道商户号(系统生成全局唯一)
    private String channelMchNo;

    /// 所属支付产品(如 wechat_pay/alipay/mock_isv)
    private String product;

    /// 是否沙箱环境(双环境并存的密钥表批量查询需携带本条件)
    private boolean sandbox;

    /// 是否启用(检查与启停解耦, 停用行照常检查, 供列表展示)
    private boolean enable;

    /// 从通道商户实体构建检查引用
    public static ChannelMerchantRef of(ChannelMerchant merchant) {
        return new ChannelMerchantRef()
                .setId(merchant.getId())
                .setMchNo(merchant.getMchNo())
                .setChannelMchNo(merchant.getChannelMchNo())
                .setProduct(merchant.getProduct())
                .setSandbox(merchant.isSandbox())
                .setEnable(merchant.getEnable());
    }
}
