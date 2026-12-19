package cn.daxpay.open.payment.trade.alloc.result.export;

import cn.daxpay.open.payment.common.convert.export.CommonExportConvertHelper;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderTypeEnum;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.write.style.ColumnWidth;

/// 分账主单导出，不包含接收方账户、扩展参数和内部错误详情。
@Data
@ColumnWidth(24)
public class AllocOrderExportResult {

    /// 平台分账单号
    @ExcelProperty("export.alloc_order.allocNo")
    private String allocNo;

    /// 商户分账单号
    @ExcelProperty("export.alloc_order.bizAllocNo")
    private String bizAllocNo;

    /// 通道分账单号
    @ExcelProperty("export.alloc_order.outAllocNo")
    private String outAllocNo;

    /// 商户号
    @ExcelProperty("export.alloc_order.mchNo")
    private String mchNo;

    /// 商户名称
    @ExcelProperty("export.alloc_order.mchName")
    private String mchName;

    /// 应用号
    @ExcelProperty("export.alloc_order.appId")
    private String appId;

    /// 平台交易号
    @ExcelProperty("export.alloc_order.tradeNo")
    private String tradeNo;

    /// 商户订单号
    @ExcelProperty("export.alloc_order.bizOrderNo")
    private String bizOrderNo;

    /// 订单标题
    @ExcelProperty("export.alloc_order.title")
    private String title;

    /// 分账类型
    @ExcelProperty("export.alloc_order.allocType")
    private String allocType;

    /// 分账金额
    @ExcelProperty("export.alloc_order.amount")
    private String amount;

    /// 订单金额
    @ExcelProperty("export.alloc_order.orderAmount")
    private String orderAmount;

    /// 币种
    @ExcelProperty("export.alloc_order.currency")
    private String currency;

    /// 分账状态
    @ExcelProperty("export.alloc_order.status")
    private String status;

    /// 支付通道
    @ExcelProperty("export.alloc_order.channel")
    private String channel;

    /// 支付产品
    @ExcelProperty("export.alloc_order.product")
    private String product;

    /// 通道商户号
    @ExcelProperty("export.alloc_order.channelMchNo")
    private String channelMchNo;

    /// 创建时间
    @ExcelProperty("export.alloc_order.createTime")
    private String createTime;

    /// 完成时间
    @ExcelProperty("export.alloc_order.finishTime")
    private String finishTime;

    public static AllocOrderExportResult from(AllocOrderResult row) {
        var result = new AllocOrderExportResult();
        result.allocNo = row.getAllocNo();
        result.bizAllocNo = row.getBizAllocNo();
        result.outAllocNo = row.getOutAllocNo();
        result.mchNo = row.getMchNo();
        result.mchName = row.getMchName();
        result.appId = row.getAppId();
        result.tradeNo = row.getTradeNo();
        result.bizOrderNo = row.getBizOrderNo();
        result.title = row.getTitle();
        result.allocType = label(row.getAllocType(), AllocOrderTypeEnum.values());
        result.amount = CommonExportConvertHelper.toAmountStr(row.getAmount(), row.getCurrency());
        result.orderAmount = CommonExportConvertHelper.toAmountStr(row.getOrderAmount(), row.getCurrency());
        result.currency = row.getCurrency();
        result.status = label(row.getStatus(), AllocOrderStatusEnum.values());
        result.channel = label(row.getChannel(), ChannelEnum.values());
        result.product = label(row.getProduct(), ProductEnum.values());
        result.channelMchNo = row.getChannelMchNo();
        result.createTime = CommonExportConvertHelper.formatDateTime(row.getCreateTime());
        result.finishTime = CommonExportConvertHelper.formatDateTime(row.getFinishTime());
        return result;
    }

    /// 枚举按当前语言翻译，历史未知编码保留原值。
    private static String label(String code, I18nSupport[] values) {
        for (var value : values) {
            if (value.getCode().equals(code)) {
                return I18nUtil.getEnumName(value);
            }
        }
        return code;
    }
}
