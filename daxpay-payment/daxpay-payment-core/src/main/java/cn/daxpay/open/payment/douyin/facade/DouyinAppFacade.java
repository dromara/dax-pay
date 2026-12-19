package cn.daxpay.open.payment.douyin.facade;

import cn.daxpay.open.payment.auth.core.AppScopeEnum;
import cn.daxpay.open.payment.douyin.enums.DyAppTypeEnum;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;

/// # 抖音开放应用解析门面
///
/// 供抖音/拉卡拉/易宝等通道统一解析 douyinAppId + Secret，避免依赖通道私有应用表。
///
public interface DouyinAppFacade {

    /// 按档位与主键加载应用视图(含 Auth)
    DyAppView getById(AppScopeEnum scope, Long id);

    /// 解析单应用：显式 channelAppId → 通道能力绑 → 产品级平台默认能力绑
    ///
    /// @param product 支付产品编码（PayProduct.code），平台默认绑按产品隔离
    DyAppView resolve(String mchNo, String channelMchNo, String capability, String channelAppId, String product);

    /// 抖音直连支付及原交易回放只使用商户号级密钥，允许传入未登记的 app_id。
    /// OAuth、转账和新增接收方仍按各自入口查本地档案，不得使用此无密钥视图。
    default DyAppView resolveDirectPayment(String mchNo, String channelMchNo, String capability, String channelAppId) {
        if (StrUtil.isNotBlank(channelAppId)) {
            return new DyAppView(AppScopeEnum.MERCHANT, null, channelAppId, null, null, null);
        }
        return resolve(mchNo, channelMchNo, capability, null, ProductEnum.DOUYIN_PAY.getCode());
    }

    /// 解析 ISV 双应用：platform(sp) + optional merchant(sub)
    ///
    /// @param product 支付产品编码（PayProduct.code）
    DyIsvAppPair resolveIsvPair(String mchNo, String channelMchNo, String capability, String channelAppId, String product);

    /// 支付链路的 H5 授权与 JS-SDK 必须与下单选用同一网站应用，不能从应用列表中任选。
    default DyAppView resolvePaymentWebApp(String mchNo, String channelMchNo, String capability, String channelAppId) {
        DyAppView app = resolve(mchNo, channelMchNo, capability, channelAppId, ProductEnum.DOUYIN_PAY.getCode());
        if (!DyAppTypeEnum.WEB_APP.getCode().equals(app.appType())) {
            // 抖音静默授权仅支持网站应用
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.payment.douyin.appTypeCapabilityMismatch");
        }
        return app;
    }

    /// 无支付路由的独立开放认证仍使用原有网站应用解析(抖音特有)
    ///
    /// 抖音 H5 授权固定使用网站应用(web_app), 与支付能力按 capability 解析的小程序/移动应用不同。
    /// 优先级: channelAppId 显式 → 商户档 web_app 首个 → 平台档 web_app 唯一命中。
    ///
    /// @param mchNo        商户号(商户档应用查询条件)
    /// @param channelMchNo 通道商户号(保留对齐签名, 当前 web_app 解析按 mchNo 隔离)
    /// @param channelAppId 显式抖音 AppId(可空)
    DyAppView resolveWebAppForH5Auth(String mchNo, String channelMchNo, String channelAppId);

    /// 按真实 douyinAppId 解析：商户档优先, 平台档兜底
    ///
    /// 供开放接口认证场景使用: 对接方传入真实抖音 AppId, 系统自行定位到对应应用。
    /// @param mchNo 商户号(商户档查询条件)
    /// @param douyinAppId 抖音 AppId(真实值, 非复合格式)
    DyAppView resolveByDouyinAppId(String mchNo, String douyinAppId);
}
