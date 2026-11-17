package cn.daxpay.open.payment.merchant.result.config;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 商户支付产品授权配置结果
///
/// 以产品全集为骨架返回, `enable` 为生效结果(已合并平台总闸与显式配置),
/// `configured` 标识是否存在显式配置, `source` 说明该结果的来源。
@Data
@Accessors(chain = true)
public class MchProductConfigResult {

    /// 显式配置主键(未配置为空)
    private Long id;

    /// 商户号
    private String mchNo;

    /// 通道编码
    private String channel;

    /// 通道名称(按请求语言本地化)
    private String channelName;

    /// 产品编码
    private String product;

    /// 产品名称(按请求语言本地化)
    private String name;

    /// 生效结果: 商户当前是否可用该产品
    private boolean enable;

    /// 是否存在显式配置(true=有行, false=默认放行)
    private boolean configured;

    /// 结果来源编码
    /// @see cn.daxpay.open.payment.merchant.enums.MchProductSourceEnum
    private String source;

    /// 结果来源名称(按请求语言本地化)
    private String sourceName;

    /// 平台产品是否启用(停用时全端不可用, 与商户授权无关)
    private boolean platformEnabled;
}
