package cn.daxpay.open.payment.common.util;

import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.hutool.core.util.StrUtil;
import lombok.experimental.UtilityClass;

/// # 支付结果落地页地址
///
/// 统一拼装「通道同步回跳 → 平台 H5 结果页」的地址, 避免各通道各写一份格式导致漂移。
///
/// ## 路径约定
/// `{paymentGatewayBaseUrl}/pay-result/{tradeNo}`
/// - `tradeNo` 为平台资金交易号([cn.daxpay.open.payment.trade.order.entity.PayTrade#tradeNo])
/// - 不带 query、不带签名: 该地址仅作"用户回来了"的触发信号, 真实状态由结果页查后端订单为准
///
/// ## 能力口径
/// 是否支持同步回跳由 [PayMethodEnum#supportsSyncReturn] 统一声明,
/// 通道实现须配套把本工具类产出的地址下发到各自的同步回跳字段
/// (支付宝 `return_url` / 微信 H5 `h5_info.app_url` 等)。
///
/// 仅做纯拼接, 地址未配置时的 fail-fast 由调用方按各自异常口径处理
/// (通道侧多为 [IllegalStateException] 或业务异常)。
@UtilityClass
public class PayResultLandingUrl {

    /// 结果页路径片段(H5 前端路由约定, 见 daxpay-h5 的 PAY_RESULT)
    private final String PAY_RESULT_PATH = "/pay-result/";

    /// 拼装落地页地址: `{baseUrl}/pay-result/{tradeNo}`
    ///
    /// @param baseUrl 平台支付网关前端地址(paymentGatewayBaseUrl, 已去尾部斜杠)
    /// @param tradeNo 平台资金交易号
    /// @return 落地页完整地址
    public String build(String baseUrl, String tradeNo) {
        return StrUtil.format("{}{}{}", baseUrl, PAY_RESULT_PATH, tradeNo);
    }

    /// 该支付方式支持同步回跳时返回落地页地址, 否则返回 null
    ///
    /// @param method  平台支付方式
    /// @param baseUrl 平台支付网关前端地址
    /// @param tradeNo 平台资金交易号
    /// @return 落地页地址; 该支付方式不支持同步回跳时返回 null
    public String buildIfSupported(PayMethodEnum method, String baseUrl, String tradeNo) {
        if (method == null || !method.supportsSyncReturn()) {
            return null;
        }
        return build(baseUrl, tradeNo);
    }
}
