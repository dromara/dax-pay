package cn.daxpay.open.payment.trade.complaint.result;

import cn.daxpay.open.platform.core.result.BaseResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/// # 投诉同步明细(管理)
///
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@Schema(title = "投诉同步明细")
public class ComplaintSyncRecordResult extends BaseResult {

    /// 所属同步任务ID
    @Schema(description = "所属同步任务ID")
    private Long taskId;

    /// 商户号
    @Schema(description = "商户号")
    private String mchNo;

    /// 渠道商户号
    @Schema(description = "渠道商户号")
    private String channelMchNo;

    /// 渠道商户名称(展示补全, 商户已删除时为空)
    @Schema(description = "渠道商户名称")
    private String channelMerchantName;

    /// 支付通道
    @Schema(description = "支付通道")
    private String channel;

    /// 支付产品
    @Schema(description = "支付产品")
    private String product;

    /// 明细状态
    @Schema(description = "明细状态")
    private String status;

    /// 拉取投诉条数
    @Schema(description = "拉取投诉条数")
    private Integer fetchedCount;

    /// 落库投诉条数
    @Schema(description = "落库投诉条数")
    private Integer savedCount;

    /// 执行耗时(毫秒)
    @Schema(description = "执行耗时(毫秒)")
    private Long costMs;

    /// 错误信息
    @Schema(description = "错误信息")
    private String errorMsg;
}
