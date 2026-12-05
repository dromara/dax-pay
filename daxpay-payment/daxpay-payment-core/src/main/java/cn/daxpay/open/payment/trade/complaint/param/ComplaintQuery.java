package cn.daxpay.open.payment.trade.complaint.param;

import cn.daxpay.open.platform.core.annotation.QueryParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉单查询参数(管理)
///
@Data
@Accessors(chain = true)
@Schema(title = "投诉单查询参数")
public class ComplaintQuery {

    /// 投诉平台类型
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "投诉平台类型")
    private String platform;

    /// 统一状态
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "统一状态")
    private String status;

    /// 是否超时
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "是否已超时")
    private Boolean overdue;

    /// 首响是否已超时
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "首响是否已超时")
    private Boolean firstReplyOverdue;

    /// 渠道投诉工单ID
    @QueryParam(type = QueryParam.CompareTypeEnum.LIKE)
    @Schema(description = "渠道投诉工单ID")
    private String channelComplaintId;

    /// 平台投诉单号
    @QueryParam(type = QueryParam.CompareTypeEnum.LIKE)
    @Schema(description = "平台投诉单号")
    private String complaintNo;

    /// 本地支付交易号
    @QueryParam(type = QueryParam.CompareTypeEnum.LIKE)
    @Schema(description = "本地支付交易号")
    private String tradeNo;

    /// 本地支付交易号(精确匹配, 订单详情关联查询用; 列表页模糊查询仍用 tradeNo)
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ, fieldName = "trade_no")
    @Schema(description = "本地支付交易号(精确匹配)")
    private String tradeNoEq;

    /// 应用编号
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "应用编号")
    private String appId;

    /// 商户号
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "商户编号")
    private String mchNo;

    /// 渠道商户号
    @QueryParam(type = QueryParam.CompareTypeEnum.EQ)
    @Schema(description = "渠道商户号")
    private String channelMchNo;
}
