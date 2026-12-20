package cn.daxpay.open.payment.trade.runtime.bo;

import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;
import java.util.Objects;

/// # 支付同步结果业务对象
///
/// 策略层与服务层之间传递的同步结果
@Data
@Accessors(chain = true)
public class PaySyncResultBo {

    /// 同步是否成功
    private boolean syncSuccess = true;

    /// 支付网关订单资金状态
    /// @see PayFundStatusEnum
    private PayFundStatusEnum payStatus;

    /// 通道订单号
    private String outOrderNo;

    /// 交易金额（最小货币单位）
    private Long amount;

    /// 实收金额（最小货币单位）
    private Long realAmount;

    /// 支付完成时间
    private OffsetDateTime finishTime;

    /// 同步时网关返回的对象，序列化为 json 字符串
    private String syncData;

    /// 错误提示码
    private String syncErrorCode;

    /// 错误提示
    private String syncErrorMsg;

    /// 付款用户 ID
    private String buyerId;

    /// 用户标识
    private String userId;

    /// 支付产品（三方通道所使用的支付产品或类型）
    private String tradeProduct;

    /// 交易方式
    private String tradeWay;

    /// 银行卡类型（借记卡/贷记卡）
    private String bankType;

    /// 支付渠道
    private PayProviderEnum provider;

    /// 透传订单号
    private String transOrderNo;

    /// 活动类型
    private String promotionType;

    /// 核心层写入经通道确认的关单动作，供本地事务记录关闭流水。
    private CloseTypeEnum confirmedCloseAction;

    /// 同步是否来自定时任务入口(异常订单发现来源区分: job-定时/sync-手动)
    private boolean fromJob;

    /// 直连和服务商查单按平台交易号核对通道的回传标识。
    public PaySyncResultBo verifyOrderNumber(String expectedOrderNo, String responseOrderNo) {
        if (syncSuccess && (StrUtil.isNotBlank(responseOrderNo) || payStatus == PayFundStatusEnum.SUCCESS)
                && !Objects.equals(expectedOrderNo, responseOrderNo)) {
            setSyncSuccess(false).setSyncErrorCode("PAY_QUERY_ORDER_MISMATCH")
                    .setSyncErrorMsg("通道查单回传的平台交易号与请求不一致");
        }
        return this;
    }
}
