package cn.daxpay.open.channel.adapay.service.direct;

import cn.daxpay.open.channel.adapay.client.credential.AdapaySdkCredential;
import cn.daxpay.open.channel.adapay.entity.direct.AdapayDirectKeyConfig;
import cn.daxpay.open.channel.adapay.strategy.product.AdapayDirectProductStrategy;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Objects;

/// # Adapay 直连通道凭证组装器
///
/// 从直连配置([AdapayDirectKeyConfig])读取 Adapay 应用 ID 与签名密钥
/// (apiKey/privateKey/publicKey), 组装为下发给子应用的通道调用凭证 [AdapaySdkCredential]。
///
/// 微信 JSAPI/小程序支付优先使用指定或原单记录的 wx_app_id，缺省时通过 [WxAppFacade#resolveOptional]
/// 按通道能力绑定、平台默认应用的顺序尽力解析。汇付后台已绑定时可不传，
/// 未绑定微信应用时凭证 wxAppId 留空, 由通道层决定是否上送。
/// 需要解析的能力范围由产品策略
/// [AdapayDirectProductStrategy#wxAppRequiredCapabilities] 声明。
@Slf4j
@Service
@RequiredArgsConstructor
public class AdapayDirectConfigAssembler {

    private final AdapayDirectKeyConfigService keyConfigService;
    private final ChannelMerchantManager channelMerchantManager;
    private final WxAppFacade wxAppFacade;
    private final AdapayDirectProductStrategy productStrategy;

    /// 组装查单、关单、退款等非下单业务的签名凭证，无需解析微信应用。
    ///
    /// @param mchNo        商户号(定位通用通道商户主表)
    /// @param channelMchNo 通道商户号(定位直连配置)
    /// @return Adapay SDK 凭证
    public AdapaySdkCredential buildConfig(String mchNo, String channelMchNo) {
        return buildConfig(mchNo, channelMchNo, null, null);
    }

    /// 支付下单凭证，channelAppId 可由商户显式指定或从原单恢复。
    public AdapaySdkCredential buildConfig(String mchNo, String channelMchNo, String capability, String channelAppId) {
        // 1. 校验通用通道商户主表存在
        channelMerchantManager.findByMchNoAndChannelMchNo(mchNo, channelMchNo)
                // 通道: 通道商户配置不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        // 2. 直连配置(Adapay 应用ID + 签名密钥)
        AdapayDirectKeyConfig keyConfig = keyConfigService.findByChannelMchNo(channelMchNo);

        // 3. 组装凭证
        var credential = new AdapaySdkCredential();
        credential.setAdapayAppId(keyConfig.getAdapayAppId());
        credential.setApiKey(keyConfig.getApiKey());
        credential.setPrivateKey(keyConfig.getPrivateKey());
        credential.setPublicKey(keyConfig.getPublicKey());

        // 4. 产品策略声明需要绑定微信应用的能力(JSAPI/小程序)尽力解析 wx_app_id(Adapay 聚合通道 wxAppId 可选)
        //    查单、关单、退款等业务不传 capability，跳过应用解析
        PayCapabilityEnum cap = PayCapabilityEnum.findByCode(capability);
        if (Objects.nonNull(cap) && productStrategy.wxAppRequiredCapabilities().contains(cap)) {
            if (StrUtil.isNotBlank(channelAppId)) {
                credential.setWxAppId(channelAppId);
            } else {
                // 聚合通道未绑定时允许省略 wx_app_id，由汇付后台处理。
                wxAppFacade.resolveOptional(mchNo, channelMchNo, capability, null, ProductEnum.ADA_PAY.getCode())
                        .ifPresent(app -> credential.setWxAppId(app.wxAppId()));
            }
        }
        return credential;
    }
}
