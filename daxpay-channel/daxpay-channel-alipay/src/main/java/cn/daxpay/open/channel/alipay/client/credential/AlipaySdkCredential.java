package cn.daxpay.open.channel.alipay.client.credential;

import lombok.Data;

/// # 支付宝 SDK 凭证
///
/// 与子应用 dax-pay-channel-one 的 `AlipaySdkCredential` 镜像, 跨 HTTP 传输时字段对齐。
/// 主应用从进件实体提取 appId / 私钥 / 证书后组装, 下发给子应用构建 AlipayClient。
@Data
public class AlipaySdkCredential {
    /// 支付宝应用ID(调用方身份, 即签名所用应用)
    private String aliAppId;
    /// 小程序应用ID(对应支付宝 op_app_id, 仅 JSAPI 支付使用)
    /// 直连模式取小程序类型应用的应用ID; 服务商模式暂无来源(不下发),
    /// 不可复用 aliAppId(服务商应用身份), 两者不一致时须以本字段下发
    private String miniAppId;
    /// 应用私钥
    private String privateKey;
    /// 支付宝公钥(公钥模式使用)
    private String alipayPublicKey;
    /// 应用公钥证书内容(证书模式使用)
    private String appCert;
    /// 支付宝公钥证书内容(证书模式使用)
    private String alipayCert;
    /// 支付宝根证书内容(证书模式使用)
    private String alipayRootCert;
    /// 网关地址(为空时按沙箱标志自动选择)
    private String serverUrl;
    /// 签名类型(默认 RSA2)
    private String signType;
    /// 鉴权方式(publickey 公钥模式 / cert 证书模式)
    private String authType;
    /// 是否沙箱环境
    private Boolean sandbox;
    /// 应用授权令牌(服务商代商户调用时使用)
    private String appAuthToken;

    /// 主扫预下单产品码，空值沿用当面付
    private String qrProductCode;
}
