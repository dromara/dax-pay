package cn.daxpay.open.channel.wechat.param.direct;

import cn.daxpay.open.platform.common.json.deserializer.CredentialKeepWhenBlankDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.experimental.Accessors;
import tools.jackson.databind.annotation.JsonDeserialize;

/// # 微信直连密钥配置保存参数(商户端)
///
/// 商户端保存/更新微信直连密钥和证书时接收的请求参数。
/// 与运营端 [WechatDirectKeyConfigParam] 的区别: 不含 mchNo, 商户号由后端从登录上下文强制注入, 防越权。
///
/// 密钥/证书字段留空即保留原值: 空串经 [CredentialKeepWhenBlankDeserializer] 归一为 null,
/// 由 convert 的空值不覆盖策略跳过更新。
@Data
@Accessors(chain = true)
@Schema(title = "微信直连密钥配置保存参数(商户端)")
public class MchWechatDirectKeyConfigParam {

    @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}")
    @Schema(description = "通道商户号")
    private String channelMchNo;

    @Pattern(regexp = "^$|^[\\s\\S]{32}$", message = "APIv3密钥长度必须为32位")
    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "API V3密钥")
    private String apiKeyV3;

    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "支付公钥")
    private String publicKey;

    @Schema(description = "支付公钥ID")
    private String publicKeyId;

    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "商户私钥")
    private String privateKey;

    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "商户证书")
    private String privateCert;

    @Schema(description = "证书序列号")
    private String certSerialNo;

    // API域名(非敏感不套凭证空值保留反序列化器, 清空即恢复官方域名)
    @Schema(description = "API域名(留空使用官方 api.mch.weixin.qq.com)")
    private String apiHostUrl;
}
