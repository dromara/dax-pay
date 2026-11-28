package cn.daxpay.open.payment.trade.alloc.auto.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 自动分账规则结果
///
/// [appName]/[groupNo]/[groupName] 由服务层批量装配(应用名取 mch_app_info, 组信息取 pay_alloc_group)。
@Data
@Accessors(chain = true)
@Schema(title = "自动分账规则结果")
public class AllocAutoRuleResult {

    /// 主键
    @Schema(description = "主键")
    private Long id;

    /// 商户编号
    @Schema(description = "商户编号")
    private String mchNo;

    /// 应用号
    @Schema(description = "应用号")
    private String appId;

    /// 应用名称
    @Schema(description = "应用名称")
    private String appName;

    /// 通道商户号
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 分账组ID
    @Schema(description = "分账组ID")
    private Long groupId;

    /// 分账组编号
    @Schema(description = "分账组编号")
    private String groupNo;

    /// 分账组名称
    @Schema(description = "分账组名称")
    private String groupName;

    /// 是否启用
    @Schema(description = "是否启用")
    private Boolean enabled;

    /// 延迟分账秒数(已与通道最小间隔取大)
    @Schema(description = "延迟分账秒数")
    private Integer delaySeconds;

    /// 更新时间
    @Schema(description = "更新时间")
    private OffsetDateTime updateTime;
}
