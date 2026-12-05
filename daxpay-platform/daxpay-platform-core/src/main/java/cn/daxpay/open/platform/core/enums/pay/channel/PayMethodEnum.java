package cn.daxpay.open.platform.core.enums.pay.channel;

import cn.daxpay.open.platform.core.exception.business.UnsupportedAbilityException;
import cn.daxpay.open.platform.core.i18n.I18nSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/// # 支付方式
///
/// 字典: pay_method；`code` 全局唯一，且仅绑定一个支付渠道。
/// `provider` 显式声明每个支付方式所属的支付渠道，供通道路由零开销解析。
/// 例外: 平台虚拟方式([#AUTO_BARCODE])不属于任何渠道, `provider` 为 null, 仅作下单入参语义标记,
/// 不参与通道路由配置, 平台在路由前即解析为真实渠道方式。
@Getter
@RequiredArgsConstructor
public enum PayMethodEnum implements I18nSupport {

    /* 聚合支付 */
    /// 聚合扫码（通道原生聚合码主扫，返回聚合二维码，不消费付款码）
    /// 被扫由平台按 authCode 前缀识别为分钱包付款码方式，与本方式无关
    AGGREGATE_PAY_QRCODE("aggregate_pay_qrcode", PayProviderEnum.AGGREGATE_PAY),

    /* 微信 */
    /// 微信小程序收银台
    WECHAT_CASHIER("wechat_cashier", PayProviderEnum.WECHAT),
    /// 微信Native
    WECHAT_QR("wechat_qr", PayProviderEnum.WECHAT),
    /// 微信JSAPI
    WECHAT_JSAPI("wechat_jsapi", PayProviderEnum.WECHAT),
    /// 微信小程序
    WECHAT_MINI("wechat_mini", PayProviderEnum.WECHAT),
    /// 微信H5
    WECHAT_H5("wechat_h5", PayProviderEnum.WECHAT),
    /// 微信APP
    WECHAT_APP("wechat_app", PayProviderEnum.WECHAT),
    /// 微信付款码
    WECHAT_BARCODE("wechat_barcode", PayProviderEnum.WECHAT),

    /* 支付宝 */
    /// 支付宝扫码
    ALIPAY_QR("alipay_qr", PayProviderEnum.ALIPAY),
    /// 支付宝 JSAPI（含小程序；官方产品码 JSAPI_PAY）
    ALIPAY_JSAPI("alipay_jsapi", PayProviderEnum.ALIPAY),
    /// 支付宝PC
    ALIPAY_PC("alipay_pc", PayProviderEnum.ALIPAY),
    /// 支付宝H5
    ALIPAY_H5("alipay_h5", PayProviderEnum.ALIPAY),
    /// 支付宝APP
    ALIPAY_APP("alipay_app", PayProviderEnum.ALIPAY),
    /// 支付宝付款码
    ALIPAY_BARCODE("alipay_barcode", PayProviderEnum.ALIPAY),

    /* 银联 */
    /// 银联扫码
    UNION_QR("union_qr", PayProviderEnum.UNION_PAY),
    /// 银联JSAPI
    UNION_JSAPI("union_jsapi", PayProviderEnum.UNION_PAY),
    /// 银联H5
    UNION_H5("union_h5", PayProviderEnum.UNION_PAY),
    /// 银联付款码
    UNION_BARCODE("union_barcode", PayProviderEnum.UNION_PAY),

    /* 抖音 */
    /// 抖音扫码
    DOUYIN_QR("douyin_qr", PayProviderEnum.DOUYIN),
    /// 抖音JSAPI
    DOUYIN_JSAPI("douyin_jsapi", PayProviderEnum.DOUYIN),
    /// 抖音H5
    DOUYIN_H5("douyin_h5", PayProviderEnum.DOUYIN),
    /// 抖音APP
    DOUYIN_APP("douyin_app", PayProviderEnum.DOUYIN),

    /* 数字人民币 */
    /// 数字人民币扫码
    ECNY_QR("ecny_qr", PayProviderEnum.ECNY),

    /* 卡组 */
    /// Visa网关
    VISA_CARD_GATEWAY("visa_card_gateway", PayProviderEnum.VISA),
    /// Visa刷卡
    VISA_CARD_PRESENT("visa_card_present", PayProviderEnum.VISA),
    /// 万事达网关
    MASTERCARD_CARD_GATEWAY("mastercard_card_gateway", PayProviderEnum.MASTERCARD),
    /// 万事达刷卡
    MASTERCARD_CARD_PRESENT("mastercard_card_present", PayProviderEnum.MASTERCARD),

    /* 平台虚拟方式 */
    /// 付款码自动识别(普通支付下单专用)
    ///
    /// 无渠道归属，不参与通道路由配置; 平台在路由前按付款码前两位前缀解析为
    /// [PayMethodEnum#WECHAT_BARCODE]/[PayMethodEnum#ALIPAY_BARCODE]/[PayMethodEnum#UNION_BARCODE] 之一并回填 method。
    /// 仅支持跟随通道路由(不可指定通道商户号)。
    AUTO_BARCODE("auto_barcode", null),

    /// 其他(无固定渠道归属)
    OTHER("other", null),
    ;

    /// 同步回跳能力清单: 生态上该支付方式会由通道把用户浏览器带回平台结果页
    ///
    /// 只登记「通道实现已配套把落地页地址下发到同步回跳字段」的方式,
    /// 生态支持但通道未接入的(银联/抖音 H5 等)暂不列入, 避免出现标记支持却不下发的假能力。
    /// 扫码类(QR)不列入: 支付动作发生在付款人手机, 回跳落在付款人设备而非发起页, 语义不同。
    /// 由支付核心的结果页落地地址工具统一消费, 各通道据此决定是否下发同步回跳字段。
    private static final Set<PayMethodEnum> SYNC_RETURN_METHODS =
            EnumSet.of(ALIPAY_PC, ALIPAY_H5, WECHAT_H5);

    /// 编码
    private final String code;

    /// 所属支付渠道(平台虚拟方式 [PayMethodEnum#AUTO_BARCODE] 与 OTHER 等无固定归属时为 null)
    private final PayProviderEnum provider;

    /// 该支付方式是否支持同步回跳(通道会把用户浏览器带回平台结果页)
    ///
    /// 能力清单见 [SYNC_RETURN_METHODS]; 通道实现须配套下发落地页地址,
    /// 否则本方法返回 true 而实际无回跳, 属通道侧缺陷。
    public boolean supportsSyncReturn() {
        return SYNC_RETURN_METHODS.contains(this);
    }

    /// 翻译 key 前缀
    @Override
    public String getI18nPrefix() {
        return "enum.pay_method";
    }

    /// 根据编码获取枚举
    public static PayMethodEnum findByCode(String code){
        return Arrays.stream(values())
                .filter(o -> Objects.equals(o.getCode(), code))
                .findFirst()
                // 不存在的支付方式
                .orElseThrow(() -> new UnsupportedAbilityException("pay.error.methodNotExist"));
    }

    /// 根据编码获取枚举, 不存在返回 null(供"未知编码走兜底分支"的场景判空, 勿用异常做控制流)
    public static PayMethodEnum findByCodeOrNull(String code){
        return Arrays.stream(values())
                .filter(o -> Objects.equals(o.getCode(), code))
                .findFirst()
                .orElse(null);
    }
}
