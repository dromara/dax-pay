package cn.daxpay.open.channel.ysep.service.config;

import cn.daxpay.open.channel.ysep.client.credential.YsepSdkCredential;
import cn.daxpay.open.channel.ysep.entity.YsepKeyConfig;
import cn.daxpay.open.channel.ysep.strategy.product.YsepPayProductStrategy;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 银盛通道凭证组装器
///
/// 从通道密钥配置([YsepKeyConfig], 按通道商户号定位)组装通道调用凭证 [YsepSdkCredential],
/// 下发给子应用 dax-pay-channel-two 发起银盛 API 调用。
///
/// 银盛一通道两产品(ysep_pay 银盛支付 / yseqt_pay 银盛e企通)共用本组装器与密钥表,
/// 通道商户号全局唯一, 行内 product 字段表达密钥行的产品归属;
/// 两产品凭证字段结构一致(businessCode 仅 ysep_pay 使用), 组装逻辑无产品分支。
/// 银盛无沙箱网关, 凭证不携带沙箱标记。
///
/// 供支付策略([cn.daxpay.open.channel.ysep.strategy.*])组装通道调用凭证。
@Slf4j
@Service
@RequiredArgsConstructor
public class YsepConfigAssembler {

    private final YsepKeyConfigService ysepKeyConfigService;
    private final WxAppFacade wxAppFacade;
    private final YsepPayProductStrategy productStrategy;

    /// 组装银盛通道调用凭证(下发给子应用)
    ///
    /// @param mchNo        商户号，须与通道商户归属一致
    /// @param channelMchNo 通道商户号(定位密钥配置)
    /// @param product      执行策略所属产品
    /// @return 银盛 SDK 凭证
    public YsepSdkCredential buildConfig(String mchNo, String channelMchNo, ProductEnum product) {
        // 密钥配置(发起方商户号 + 收款商户号 + 证书对, 关键字段缺失 fail-fast)
        YsepKeyConfig keyConfig = ysepKeyConfigService.getByChannelMchNoForPay(mchNo, channelMchNo, product);

        // 组装凭证
        YsepSdkCredential credential = new YsepSdkCredential();
        credential.setSponsorMchNo(keyConfig.getSponsorMchNo());
        credential.setPayeeMchNo(keyConfig.getPayeeMchNo());
        credential.setBusinessCode(keyConfig.getBusinessCode());
        credential.setMerchantCertPfx(keyConfig.getMerchantCertPfx());
        credential.setMerchantCertPassword(keyConfig.getMerchantCertPassword());
        credential.setYsepayPublicCert(keyConfig.getYsepayPublicCert());
        return credential;
    }

    /// 新支付要求上游身份完整，历史查单和退款不额外要求业务代码。
    public YsepSdkCredential preparePayment(NormalPayParam payParam, ProductEnum product) {
        var credential = buildConfig(payParam.getMchNo(), payParam.getChannelMchNo(), product);
        if (StrUtil.isBlank(credential.getPayeeMchNo())
                || (product == ProductEnum.YSEP_PAY && StrUtil.isBlank(credential.getBusinessCode()))) {
            throw new BizInfoException("error.channel.ysep.invalidIdentity");
        }
        resolveWxAppIfRequired(payParam, product);
        return credential;
    }

    /// 微信 JSAPI/小程序支付在建单前解析应用，Two 的两种下单接口均要求 appId。
    ///
    /// 解析顺序: 显式 channelAppId → 通道商户能力绑定(仅商户档) → 产品级平台默认绑,
    /// 与 [WxAppFacade#resolve] 一致; 仅产品策略([YsepPayProductStrategy#wxAppRequiredCapabilities])
    /// 声明需要应用的能力(JSAPI/小程序)解析, 其余能力(扫码/H5/支付宝/银联)不解析。
    /// 已指定的 AppId 直接使用，不查询应用档案。
    ///
    /// 两产品所需能力集合一致，默认应用严格按执行策略的产品码隔离。
    ///
    /// @param payParam 支付参数(channelAppId 回填后经子应用装 wxAppId 上送)
    public void resolveWxAppIfRequired(NormalPayParam payParam, ProductEnum product) {
        PayCapabilityEnum cap = PayCapabilityEnum.findByCode(payParam.getCapability());
        // 非微信应用所需能力(扫码/H5/支付宝/银联)不解析
        if (Objects.isNull(cap) || !productStrategy.wxAppRequiredCapabilities().contains(cap)) {
            return;
        }
        if (StrUtil.isNotBlank(payParam.getChannelAppId())) {
            return;
        }
        var app = wxAppFacade.resolve(payParam.getMchNo(), payParam.getChannelMchNo(), payParam.getCapability(),
                null, product.getCode());
        payParam.setChannelAppId(app.wxAppId());
    }
}
