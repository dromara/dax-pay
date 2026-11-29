package cn.daxpay.open.channel.wechat.result.complaint;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉回调配置结果
///
/// 平台侧开关状态与通道侧实际注册地址的合并视图, 供运营端展示与校准。
@Data
@Accessors(chain = true)
@Schema(title = "投诉回调配置结果")
public class WechatComplaintNotifyConfigResult {

    @Schema(description = "商户号")
    private String mchNo;

    @Schema(description = "通道商户号")
    private String channelMchNo;

    @Schema(description = "支付产品")
    private String product;

    @Schema(description = "全局回调开关是否开启")
    private Boolean globalEnabled;

    @Schema(description = "平台侧是否启用")
    private Boolean enabled;

    @Schema(description = "平台侧回调地址")
    private String notifyUrl;

    @Schema(description = "注册状态")
    private String registerStatus;

    @Schema(description = "最近注册时间")
    private OffsetDateTime lastRegisterTime;

    @Schema(description = "最近失败原因")
    private String lastError;

    @Schema(description = "通道侧已注册地址")
    private String channelRegisteredUrl;

    @Schema(description = "平台后端地址")
    private String backendBaseUrl;

    @Schema(description = "后端地址是否满足 HTTPS")
    private Boolean httpsReady;
}
