package cn.daxpay.open.payment.trade.runtime;

import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.business.UnsupportedAbilityException;

import java.util.Set;

import static cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum.*;

/// 仅列出已有策略但动作受限的产品。其他产品仍由策略工厂校验，不能据此自动开通。
public final class TradeCapabilities {
    private TradeCapabilities() {}

    private static final Set<String> LOCAL_ONLY = Set.of(
            KUAIQIAN_PAY.getCode(), SAND_PAY.getCode(), XINGYI_PAY.getCode(), LONG_PAY.getCode(),
            SHOUQIANBA.getCode(), LLIAN_PAY.getCode(), JL_PAY.getCode(), HELI_PAY.getCode(),
            FUBEI_PAY.getCode(), EPAY_LINKS.getCode(), CPCN_PAY.getCode(), BAOFU_PAY.getCode(),
            YIZHIFU_PAY.getCode(), DUOLABAO_PAY.getCode(), YOUZAN_PAY.getCode(), UMF_PAY.getCode(),
            YISHENG_PAY.getCode());

    private static final Set<String> NO_PAY_QUERY = Set.of(
            YOUZAN_PAY.getCode(), UMF_PAY.getCode(), LONG_PAY.getCode());

    private static final Set<String> NO_REFUND_QUERY = Set.of(
            KUAIQIAN_PAY.getCode(), SAND_PAY.getCode(), XINGYI_PAY.getCode(), LONG_PAY.getCode(),
            SHOUQIANBA.getCode(), LLIAN_PAY.getCode(), JL_PAY.getCode(), HELI_PAY.getCode(),
            FUBEI_PAY.getCode(), EPAY_LINKS.getCode(), CPCN_PAY.getCode(), BAOFU_PAY.getCode(),
            YIZHIFU_PAY.getCode(), DUOLABAO_PAY.getCode(), YOUZAN_PAY.getCode(), UMF_PAY.getCode(),
            YISHENG_PAY.getCode(), YSEP_PAY.getCode(), YSEQT_PAY.getCode(), FUYOU_INTERNET.getCode(),
            FUYOU_H5.getCode());

    public static boolean lacksPayQuery(String product) {
        return product != null && NO_PAY_QUERY.contains(product);
    }

    public static boolean lacksRefundQuery(String product) {
        return product != null && NO_REFUND_QUERY.contains(product);
    }

    public static void requireRefund(String product) {
        if (LONG_PAY.getCode().equals(product)) {
            // 当前产品未接入在线退款
            throw new UnsupportedAbilityException("pay.error.noOnlineRefund", product);
        }
    }

    public static void requireRefundQuery(String product) {
        if (lacksRefundQuery(product)) {
            // 退款结果需要等待通知或核对通道账单
            throw new UnsupportedAbilityException("pay.error.noRefundQuery", product);
        }
    }

    /// 仅区分新流水的执行范围，不改变原有资金状态与关闭原因。
    public static CloseTypeEnum recordType(String product, CloseTypeEnum type) {
        if (product == null || !LOCAL_ONLY.contains(product)) {
            return type;
        }
        return switch (type) {
            case CANCEL -> CloseTypeEnum.LOCAL_CANCEL;
            case CLOSE -> CloseTypeEnum.LOCAL_CLOSE;
            case TIMEOUT -> CloseTypeEnum.LOCAL_TIMEOUT;
            default -> type;
        };
    }
}
