package cn.daxpay.open.payment.wx.facade;

import cn.daxpay.open.payment.auth.core.AppScopeEnum;

import java.util.Optional;

/// # 微信开放应用解析门面
///
/// 供微信/拉卡拉/易宝等通道统一解析 wxAppId + Secret，避免依赖通道私有应用表。
///
public interface WxAppFacade {

    /// 按档位与主键加载应用视图(含 Auth)
    WxAppView getById(AppScopeEnum scope, Long id);

    /// 解析单应用：显式 channelAppId → 通道能力绑 → 产品级平台默认能力绑
    ///
    /// 显式 channelAppId 未登记时按透传处理: 返回视图仅含 AppId, [WxAppView#id]/[WxAppView#appSecret]
    /// 为空; 平台承接 OAuth 等依赖应用密钥的场景须以 id 为空识别并拦截, 支付/聚合通道按 AppId 直接上送即可。
    ///
    /// @param product 支付产品编码（PayProduct.code），平台默认绑按产品隔离
    WxAppView resolve(String mchNo, String channelMchNo, String capability, String channelAppId, String product);

    /// 尽力解析单应用，解析不到返回 [Optional.empty] 而非抛异常
    ///
    /// 解析顺序与 [resolve] 一致，区别仅在于未命中时不抛异常。
    /// 供聚合通道(如 Adapay)在 wxAppId 可选场景使用: 通道商户未绑定微信应用时,
    /// 凭证 wxAppId 留空, 由通道层决定是否上送。
    ///
    /// @param product 支付产品编码（PayProduct.code），平台默认绑按产品隔离
    Optional<WxAppView> resolveOptional(String mchNo, String channelMchNo, String capability, String channelAppId, String product);

    /// 解析 ISV 双应用：platform(sp) + optional merchant(sub)
    ///
    /// 显式 channelAppId 未登记时抛错(不透传): sp/sub 应用为服务商侧管理资产,
    /// 服务商模式的调用凭证依赖其登记配置。
    ///
    /// @param product 支付产品编码（PayProduct.code）
    WxIsvAppPair resolveIsvPair(String mchNo, String channelMchNo, String capability, String channelAppId, String product);

    /// 微信服务商支付与授权共用解析。新单按产品能力确定 sp，旧单按实际应用快照回放。
    WxIsvAppPair resolvePaymentPair(String mchNo, String channelMchNo, String capability,
                                    String channelAppId, boolean replay);

    /// 解析产品级平台档应用(sp)
    ///
    /// 供**无 capability 语义**的场景使用(如分账接收方报备: 微信服务商的 sp 应用是该产品的
    /// 服务商应用, 不区分支付能力)。取该产品下**唯一**的平台档应用:
    /// - 该产品未绑定平台档应用: 返回 null(由调用方决定提示文案)
    /// - 绑定了多个不同平台档应用: 抛歧义异常, 要求显式指定或收敛产品能力绑定
    ///
    /// @param product 支付产品编码（PayProduct.code）
    WxAppView resolveProductPlatformApp(String product);

    /// 按真实 wxAppId 解析：商户档优先, 平台档兜底
    ///
    /// 供开放接口认证场景使用: 对接方传入真实微信 AppId, 系统自行定位到对应应用。
    /// @param mchNo 商户号(商户档查询条件)
    /// @param wxAppId 微信 AppId(真实值, 非复合格式)
    WxAppView resolveByWxAppId(String mchNo, String wxAppId);

    /// 支付授权回放按原单的应用档位取密钥，不用当前绑定推断。同名应用不能跨档位替换。
    WxAppView resolveSnapshotPayer(String mchNo, String spAppId, String subAppId);
}
