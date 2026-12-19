package cn.daxpay.open.channel.alipay.code;

import cn.hutool.core.util.StrUtil;

/// # 支付宝扫码产品口径
///
/// 主扫支付走 `alipay.trade.precreate`(统一收单线下交易预创建), 该接口按 `product_code`
/// 区分使用哪个签约产品; 不传时按当面付处理。
///
/// 渠道商户上的口径字段为空即表示当面付, 与存量行为一致; 目前仅登记「订单码支付」一个显式值,
/// 后续接入其他扫码产品时在此扩充, 前端选项与库值均以本类为准。
public final class AlipayQrProductCode {

    private AlipayQrProductCode() {
    }

    /// 订单码支付: 预下单固定上送的产品码
    public static final String ORDER_CODE = "QR_CODE_OFFLINE";

    /// 是否为受支持的口径值(空值合法, 语义为当面付)
    public static boolean isValid(String code) {
        return StrUtil.isBlank(code) || ORDER_CODE.equals(code);
    }

    /// 落库归一: 空白转为 null, 避免库内同时存在 null 与空串两种等价状态
    public static String normalize(String code) {
        return StrUtil.isBlank(code) ? null : code;
    }
}
