package cn.daxpay.open.channel.wechat.param.isv;

import cn.daxpay.open.platform.common.json.deserializer.CredentialKeepWhenBlankDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.experimental.Accessors;
import tools.jackson.databind.annotation.JsonDeserialize;

/// # 微信服务商密钥配置保存参数
///
@Data
@Accessors(chain = true)
@Schema(title = "微信服务商密钥配置保存参数")
public class WechatIsvKeyConfigParam {

    @NotBlank(message = "{validation.field.product.notBlank}")
    @Schema(description = "产品编码")
    private String product;

    @NotBlank(message = "{validation.field.wxMchId.notBlank}")
    @Schema(description = "微信服务商商户号")
    private String wxMchId;

    @Pattern(regexp = "^$|^[\\s\\S]{32}$", message = "APIv3密钥长度必须为32位")
    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "API V3密钥(加密存储)")
    private String apiKeyV3;

    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "支付公钥(加密存储)")
    private String publicKey;

    @Schema(description = "支付公钥ID")
    private String publicKeyId;

    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "apiclient_key证书(加密存储)")
    private String privateKey;

    @JsonDeserialize(using = CredentialKeepWhenBlankDeserializer.class)
    @Schema(description = "apiclient_cert证书(加密存储)")
    private String privateCert;

    @Schema(description = "证书序列号")
    private String certSerialNo;

    // API域名(非敏感不套凭证空值保留反序列化器, 清空即恢复官方域名)
    @Schema(description = "API域名(留空使用官方 api.mch.weixin.qq.com)")
    private String apiHostUrl;
}
