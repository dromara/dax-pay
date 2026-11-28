package cn.daxpay.open.payment.unipay.param.trade.alloc;

import cn.daxpay.open.payment.unipay.param.MerchantPaymentCommonParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/// # 统一分账参数(对外签名)
///
/// 商户系统通过 RSA 签名调用 /unipay/alloc 发起分账。
/// 接收方列表直接传入完整明细(极简模式, 接收方绑定由调用方提前在通道侧完成)。
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(title = "统一分账参数")
public class UnipayAllocParam extends MerchantPaymentCommonParam {

    /// 商户分账单号(幂等键, 同一应用下唯一)
    @Schema(description = "商户分账单号")
    @NotBlank(message = "{validation.field.bizAllocNo.notBlank}")
    @Size(max = 100, message = "{validation.field.bizAllocNo.size}")
    private String bizAllocNo;

    /// 原支付资金交易号(tradeNo 与 bizOrderNo 二选一, tradeNo 优先)
    @Schema(description = "原支付资金交易号")
    @Size(max = 100, message = "{validation.field.tradeNo.size}")
    private String tradeNo;

    /// 原支付商户业务订单号(tradeNo 为空时用此定位原支付)
    @Schema(description = "原支付商户业务订单号")
    @Size(max = 100, message = "{validation.field.bizOrderNo.size}")
    private String bizOrderNo;

    /// 分账标题
    @Schema(description = "分账标题")
    @Size(max = 100, message = "{validation.field.title.size}")
    private String title;

    /// 分账描述
    @Schema(description = "分账描述")
    @Size(max = 500, message = "{validation.field.description.size}")
    private String description;

    /// 接收方列表(与分账组二选一; 同时为空或同时传由编排层拒绝)
    @Size(max = 50, message = "{validation.field.receivers.size}")
    @Valid
    @Schema(description = "接收方列表")
    private List<ReceiverParam> receivers;

    /// 分账组编号(与接收方列表二选一; 传入后按组成员比例折算金额, 成员须提前在通道侧完成绑定)
    @Schema(description = "分账组编号")
    @Size(max = 32, message = "{validation.field.groupNo.size}")
    private String groupNo;

    /// 分账完结模式: auto(默认, 发起即解冻剩余, 单次即完结) / manual(保持冻结, 可追加多次分账)
    ///
    /// 仅支持多次分账的通道接受 manual, 之后须另行调用完结接口解冻剩余; 非法取值由编排层校验拒绝。
    /// @see cn.daxpay.open.payment.trade.alloc.enums.AllocFinishModeEnum
    @Schema(description = "分账完结模式(auto/manual)")
    @Size(max = 32, message = "{validation.field.finishMode.size}")
    private String finishMode;

    /// 商户扩展参数, 回调时原样返回
    @Schema(description = "商户扩展参数")
    @Size(max = 500, message = "{validation.field.attach.size}")
    private String attach;

    /// 异步通知地址
    @Schema(description = "异步通知地址")
    @Size(max = 200, message = "{validation.field.notifyUrl.size}")
    private String notifyUrl;

    /// 分账接收方参数(单个)
    @Data
    @Schema(title = "分账接收方参数")
    public static class ReceiverParam {

        /// 接收方类型
        /// @see cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum
        @Schema(description = "接收方类型")
        @NotBlank(message = "{validation.field.receiverType.notBlank}")
        @Size(max = 32, message = "{validation.field.receiverType.size}")
        private String receiverType;

        /// 接收方账号
        @Schema(description = "接收方账号")
        @NotBlank(message = "{validation.field.receiverAccount.notBlank}")
        @Size(max = 128, message = "{validation.field.receiverAccount.size}")
        private String receiverAccount;

        /// 接收方姓名(部分通道/类型必填)
        @Schema(description = "接收方姓名")
        @Size(max = 64, message = "{validation.field.receiverName.size}")
        private String receiverName;

        /// 分账金额(分, 与 unipay 契约金额单位统一)
        @Schema(description = "分账金额(分)")
        @NotNull(message = "{validation.field.amount.notNull}")
        @Min(value = 1, message = "{validation.field.amount.min}")
        @Max(value = 9999999999L, message = "{validation.field.amount.max}")
        private Long amount;
    }
}
