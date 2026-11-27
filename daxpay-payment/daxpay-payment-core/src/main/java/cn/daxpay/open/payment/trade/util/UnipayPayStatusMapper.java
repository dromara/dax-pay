package cn.daxpay.open.payment.trade.util;

import cn.daxpay.open.payment.trade.enums.GatewayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.platform.core.enums.pay.pay.PayStatusEnum;
import cn.hutool.core.util.StrUtil;

import java.util.Objects;

/// # unipay 对外支付状态归一
///
/// 内部存在资金态([PayFundStatusEnum])与两套容器态([NormalPayOrderStatusEnum] /
/// [GatewayOrderStatusEnum]), 对外契约只暴露一套 [PayStatusEnum](wait/progress/success/
/// fail/close/cancel/timeout), 由本类统一映射, 避免同名 `status` 在不同接口含义不同。
///
/// 判定顺序: 已收款(success) > 容器过期(timeout) > 资金态 > 容器态。
/// 网关单在用户选支付方式前没有资金交易, 走容器态映射, 不会出现空值。
public final class UnipayPayStatusMapper {

    private UnipayPayStatusMapper() {
    }

    /// 解析对外支付状态
    ///
    /// @param fundStatus      资金态编码, 可空(网关预下单未支付时无资金交易)
    /// @param tradeType       交易形态([PayTradeTypeEnum]), 资金态为空时用于选择容器态口径
    /// @param containerStatus 容器业务态编码, 可空
    public static String resolve(String fundStatus, String tradeType, String containerStatus) {
        // 已收款优先: 过期后补付成功等场景以资金结果为准
        if (Objects.equals(fundStatus, PayFundStatusEnum.SUCCESS.getCode())) {
            return PayStatusEnum.SUCCESS.getCode();
        }
        // 容器已过期: 资金态此时多为 close, 无法区分主动关单与超时关单, 容器态可区分
        if (Objects.equals(containerStatus, NormalPayOrderStatusEnum.EXPIRED.getCode())
                || Objects.equals(containerStatus, GatewayOrderStatusEnum.EXPIRED.getCode())) {
            return PayStatusEnum.TIMEOUT.getCode();
        }
        if (StrUtil.isNotBlank(fundStatus)) {
            return fromFund(fundStatus);
        }
        return fromContainer(tradeType, containerStatus);
    }

    /// 资金态 → 对外状态
    private static String fromFund(String fundStatus) {
        if (Objects.equals(fundStatus, PayFundStatusEnum.INIT.getCode())) {
            return PayStatusEnum.WAIT.getCode();
        }
        if (Objects.equals(fundStatus, PayFundStatusEnum.PROCESSING.getCode())) {
            return PayStatusEnum.PROGRESS.getCode();
        }
        if (Objects.equals(fundStatus, PayFundStatusEnum.FAIL.getCode())) {
            return PayStatusEnum.FAIL.getCode();
        }
        if (Objects.equals(fundStatus, PayFundStatusEnum.CLOSE.getCode())) {
            return PayStatusEnum.CLOSE.getCode();
        }
        if (Objects.equals(fundStatus, PayFundStatusEnum.CANCEL.getCode())) {
            return PayStatusEnum.CANCEL.getCode();
        }
        return PayStatusEnum.WAIT.getCode();
    }

    /// 容器态 → 对外状态(区分网关/普通口径)
    private static String fromContainer(String tradeType, String containerStatus) {
        if (StrUtil.isBlank(containerStatus)) {
            return PayStatusEnum.WAIT.getCode();
        }
        if (Objects.equals(tradeType, PayTradeTypeEnum.GATEWAY.getCode())) {
            if (Objects.equals(containerStatus, GatewayOrderStatusEnum.PAYING.getCode())) {
                return PayStatusEnum.PROGRESS.getCode();
            }
            if (Objects.equals(containerStatus, GatewayOrderStatusEnum.PAID.getCode())) {
                return PayStatusEnum.SUCCESS.getCode();
            }
            if (Objects.equals(containerStatus, GatewayOrderStatusEnum.FAILED.getCode())) {
                return PayStatusEnum.FAIL.getCode();
            }
            if (Objects.equals(containerStatus, GatewayOrderStatusEnum.CLOSED.getCode())) {
                return PayStatusEnum.CLOSE.getCode();
            }
            return PayStatusEnum.WAIT.getCode();
        }
        if (Objects.equals(containerStatus, NormalPayOrderStatusEnum.PAID.getCode())) {
            return PayStatusEnum.SUCCESS.getCode();
        }
        if (Objects.equals(containerStatus, NormalPayOrderStatusEnum.FAILED.getCode())) {
            return PayStatusEnum.FAIL.getCode();
        }
        if (Objects.equals(containerStatus, NormalPayOrderStatusEnum.CLOSED.getCode())) {
            return PayStatusEnum.CLOSE.getCode();
        }
        return PayStatusEnum.WAIT.getCode();
    }
}
