package cn.daxpay.open.payment.merchant.result.channel;

import cn.daxpay.open.payment.common.result.MchBaseResult;
import cn.daxpay.open.platform.core.enums.channel.ChannelMerchantSourceEnum;
import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.platform.core.annotation.Trans;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.List;

/// # 通道商户信息
///
@EqualsAndHashCode(callSuper = true)
@Data
@FieldNameConstants
@Accessors(chain = true)
@Schema(title = "通道商户信息")
public class ChannelMerchantResult extends MchBaseResult {

    /// 申请单ID
    @Schema(description = "申请单ID")
    private Long applyId;

    /// 通道商户号
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 商户全称
    @Schema(description = "商户全称")
    private String channelMerchantName;

    /// 所属支付产品
    @Schema(description = "所属支付产品")
    private String product;

    /// 通道商户创建来源
    /// @see ChannelMerchantSourceEnum
    @Schema(description = "创建来源")
    private String source;

    /// 是否启用
    @Schema(description = "是否启用")
    private Boolean enable;

    /// 是否沙箱(创建时按当时产品 activeEnv 固化写入, 之后不随产品切换改变)
    @Schema(description = "是否沙箱(创建时固化的环境标识)")
    private boolean sandbox;

    /// 是否支持沙箱环境(所属产品的能力标志, 决定前端是否展示环境标签)
    @Schema(description = "是否支持沙箱环境")
    private Boolean sandboxSupport;

    @Schema(description = "上游商户号")
    private String upstreamMchNo;

    @Schema(description = "配置状态：alert / hint / pass，未检查时为空")
    private String configStatus;

    @Schema(description = "已被路由或收银台直接引用但未配置就绪的能力")
    private List<String> unresolvedCapabilities;

    /// 配置完整性: true 已配齐 / false 待配置(见 missingFields); null 未实现检查器, 前端不渲染
    @Schema(description = "通道商户配置是否完整(未实现检查器时为 null)")
    private Boolean configured;

    /// 缺失字段码列表(前端 i18n 翻译; configured=false 时非空, 其余为 null)
    @Schema(description = "缺失字段码列表(字段码由前端词条翻译)")
    private List<String> missingFields;

}
