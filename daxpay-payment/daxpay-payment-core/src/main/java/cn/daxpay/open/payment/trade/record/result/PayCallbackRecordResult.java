package cn.daxpay.open.payment.trade.record.result;

import cn.daxpay.open.payment.common.result.MchBaseResult;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.core.annotation.Trans;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.core.enums.pay.trade.TradeFlowTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

/// # 通道入站回调记录结果
///
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@FieldNameConstants
@Schema(title = "通道入站回调记录")
public class PayCallbackRecordResult extends MchBaseResult {

    @Schema(description = "应用号")
    private String appId;

    @Schema(description = "通道商户号")
    private String channelMchNo;

    /// 通道商户名称(由 channelMchNo 翻译)
    @Trans(
            entity = ChannelMerchant.class,
            source = Fields.channelMchNo,
            on = ChannelMerchant.Fields.channelMchNo,
            result = ChannelMerchant.Fields.channelMerchantName)
    @Schema(description = "通道商户名称")
    private String channelMerchantName;

    @Schema(description = "平台交易号")
    private String tradeNo;

    @Schema(description = "通道交易号")
    private String outTradeNo;

    /// @see ProductEnum
    @Schema(description = "支付产品")
    private String product;

    /// @see TradeFlowTypeEnum
    @Schema(description = "回调类型")
    private String callbackType;

    @Schema(description = "通知消息内容(JSON)")
    private String notifyInfo;

    /// 当前登录用户是否可查看原始报文(详情仅回填标志, 报文经独立端点按权限返回)
    @Schema(description = "是否可查看原始报文")
    private Boolean notifyViewable;

    /// @see CallbackStatusEnum
    @Schema(description = "回调处理状态")
    private String status;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "关联交易类型 normal/gateway/refund/transfer/alloc，无法定位时为空")
    private String bizType;

    @Schema(description = "关联交易主键")
    private Long bizId;
}
