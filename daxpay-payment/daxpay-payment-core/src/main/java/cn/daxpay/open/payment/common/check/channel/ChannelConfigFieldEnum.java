package cn.daxpay.open.payment.common.check.channel;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// # 通道配置字段码枚举
///
/// 配置完整性检查结果的缺失字段码, 供各通道 [ChannelMerchantConfigChecker] 与
/// 应用支付配置检查(AppPayConfigCheckService, 应用级三卡检查)复用。
/// 后端只回传字段码, 中文展示文案由前端 i18n 词条翻译(词条命名对齐本枚举 code 小驼峰)。
/// 同一字段码可被多个通道复用(如 PRIVATE_KEY 通用于各通道商户私钥)。
@Getter
@RequiredArgsConstructor
public enum ChannelConfigFieldEnum {

    // ===== 通道商户/绑定类 =====

    /// 通道商户标识(微信直连商户号/支付宝商户 PID 等通道侧主体号未填)
    MCH_NO("mchNo"),
    /// 服务商子商户号(特约商户号未填)
    SUB_MCH_NO("subMchNo"),
    /// 服务商应用(支付宝服务商绑定未关联应用)
    ISV_APP_ID("isvAppId"),
    /// 终端号(聚合类通道终端/设备号未填)
    TERM_NO("termNo"),
    /// 合作方编号(系统编号/客户编号/代理商编号类主体标识未填)
    PARTNER_ID("partnerId"),
    /// 门店号(通道侧门店/网点标识未填)
    STORE_ID("storeId"),

    // ===== 应用与授权类 =====

    /// 通道应用(支付宝直连应用未创建或应用 ID 未填)
    APP_ID("appId"),
    /// 小程序应用ID(JSAPI 支付要求"唤起收银台的小程序应用ID"未配置, 对应支付宝 op_app_id)
    MINI_APP_ID("miniAppId"),
    /// 应用密钥(抖音等通道应用 secret 未填)
    APP_SECRET("appSecret"),
    /// 应用授权令牌(服务商代子商户调用的授权凭据未获取)
    AUTH_TOKEN("authToken"),
    /// 未绑定支付应用(存在通道商户但未挂任何支付应用)
    NO_APP_BOUND("noAppBound"),
    /// 未绑定支付能力(应用未挂接任何支付能力)
    NO_CAPABILITY_BOUND("noCapabilityBound"),

    // ===== 密钥/证书类 =====

    /// API 密钥(微信 APIv3 密钥等)
    API_KEY("apiKey"),
    /// 商户私钥(请求签名用私钥未配置)
    PRIVATE_KEY("privateKey"),
    /// 支付/平台公钥(微信支付公钥及公钥 ID 等, 公钥与证书模式至少其一)
    PUBLIC_KEY("publicKey"),
    /// 平台公钥(支付宝公钥等平台侧验签公钥未配置)
    PLATFORM_PUBLIC_KEY("platformPublicKey"),
    /// 商户证书(应用公钥证书未上传)
    MERCHANT_CERT("merchantCert"),
    /// 平台证书(平台公钥证书未上传)
    PLATFORM_CERT("platformCert"),
    /// 平台根证书(平台 CA 根证书未上传)
    PLATFORM_ROOT_CERT("platformRootCert"),
    /// 证书序列号(商户 API 证书序列号未填)
    CERT_SERIAL_NO("certSerialNo"),
    /// 网关地址(自定义网关地址类必填项未填)
    GATEWAY_URL("gatewayUrl"),
    /// 证书/序列号(商户证书序列号等序列标识未填)
    SERIAL_NUMBER("serialNumber"),
    /// 加密密钥(通道要求的对称加密密钥未填)
    ENCRYPT_KEY("encryptKey"),
    /// 访问凭据(通道开放接口的 accessKey/accessId 类凭据未填)
    ACCESS_KEY("accessKey"),
    /// 签名编号(签名协议编号类配置未填)
    SIGN_NO("signNo"),
    /// 终端序列号(硬件终端序列号未填)
    TERMINAL_SN("terminalSn"),
    /// 终端密钥(硬件终端激活密钥未填)
    TERMINAL_KEY("terminalKey"),
    /// 密钥配置缺失(整块密钥材料未配置, 不逐项区分时使用)
    KEY_CONFIG_MISSING("keyConfigMissing"),

    // ===== 业务参数类 =====

    /// 订单前缀(通道要求的订单号前缀未填)
    ORDER_PREFIX("orderPrefix"),
    /// 业务码(通道要求的产品/业务类型代码未填)
    BUSINESS_CODE("businessCode"),

    // ===== 应用支付配置类(路由/网关聚合/收银台) =====

    /// 路由策略未配置(该应用未创建支付路由策略)
    ROUTE_STRATEGY_MISSING("routeStrategyMissing"),
    /// 路由映射未配置(路由策略下无基础/场景映射明细)
    ROUTE_MAPPING_MISSING("routeMappingMissing"),
    /// 网关支付环境未配置(网关支付配置缺失或客户端环境明细为空)
    GATEWAY_CLIENT_ENV_MISSING("gatewayClientEnvMissing"),
    /// 收银台支付项未配置(该应用未配置任何收银台支付项)
    CASHIER_ITEM_MISSING("cashierItemMissing"),
    ;

    /// 字段码(传输/前端 i18n 词条用小驼峰 code)
    private final String code;
}
