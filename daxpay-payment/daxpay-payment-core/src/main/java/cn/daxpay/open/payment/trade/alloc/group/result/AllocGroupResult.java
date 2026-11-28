package cn.daxpay.open.payment.trade.alloc.group.result;

import cn.daxpay.open.platform.core.result.BaseResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 分账组列表结果
///
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(title = "分账组列表结果")
public class AllocGroupResult extends BaseResult {

    /// 分账组编号
    @Schema(description = "分账组编号")
    private String groupNo;

    /// 分账组名称
    @Schema(description = "分账组名称")
    private String name;

    /// 商户编号
    @Schema(description = "商户编号")
    private String mchNo;

    /// 通道商户号
    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 是否默认组
    @Schema(description = "是否默认组")
    private Boolean defaultGroup;

    /// 成员数
    @Schema(description = "成员数")
    private Integer memberCount;

    /// 成员比例合计(万分比)
    @Schema(description = "成员比例合计(万分比)")
    private Integer totalRatio;

    /// 更新时间
    @Schema(description = "更新时间")
    private OffsetDateTime updateTime;
}
