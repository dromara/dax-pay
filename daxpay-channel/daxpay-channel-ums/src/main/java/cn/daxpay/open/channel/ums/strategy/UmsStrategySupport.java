package cn.daxpay.open.channel.ums.strategy;

import cn.daxpay.open.channel.ums.client.enums.UmsPayMethod;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;

/// # 银联商务产品策略辅助
///
/// 按支付产品决定 close/sync/refund/refundSync 下发给子应用的通道支付方式([UmsPayMethod])。
///
/// 扫码走 bills，付款码走 POSLink。APP 和 H5 共用 netpay 端点，按 instMid 区分。
public final class UmsStrategySupport {

    private UmsStrategySupport() {
    }

    /// 按产品解析关单/查单/退款/退款查询时下发给子应用的通道支付方式
    public static UmsPayMethod resolveCloseSyncMethod(ProductEnum product) {
        // APP 两种钱包的订单维护接口相同，只需传递 APP 业务类型
        return switch (product) {
            case UMS_QRCODE -> UmsPayMethod.QRCODE;
            case UMS_BARCODE -> UmsPayMethod.BARCODE;
            case UMS_APP -> UmsPayMethod.WECHAT_APP;
            default -> UmsPayMethod.ALIPAY_H5;
        };
    }
}
