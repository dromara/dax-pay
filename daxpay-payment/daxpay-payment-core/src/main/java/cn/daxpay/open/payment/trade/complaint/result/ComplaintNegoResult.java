package cn.daxpay.open.payment.trade.complaint.result;

import cn.daxpay.open.payment.common.result.MchBaseResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 投诉协商记录(管理)
///
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@Schema(title = "投诉协商记录")
public class ComplaintNegoResult extends MchBaseResult {

    /// 投诉单主表ID
    @Schema(description = "投诉单主表ID")
    private Long complaintId;

    /// 协商方向
    @Schema(description = "协商方向")
    private String direction;

    /// 留言内容
    @Schema(description = "留言内容")
    private String content;

    /// 图片凭证 ID 列表(JSON 数组字符串)
    @Schema(description = "图片凭证ID列表(JSON 数组字符串)")
    private String imageIds;

    /// 记录来源
    @Schema(description = "记录来源")
    private String source;

    /// 处理人名称(本地回复时记录)
    @Schema(description = "处理人名称(本地回复时记录)")
    private String operatorName;

    /// 协商发生时间
    @Schema(description = "协商发生时间")
    private OffsetDateTime negoTime;
}
