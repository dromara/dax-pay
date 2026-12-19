package cn.daxpay.open.channel.alipay.service.isv;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.dao.isv.AlipayIsvAppManager;
import cn.daxpay.open.channel.alipay.dao.isv.AlipayIsvChannelMerchantManager;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvApp;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvAppKeyConfig;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvChannelMerchant;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 支付宝服务商通道凭证组装器
///
/// 从服务商应用([AlipayIsvApp] + [AlipayIsvAppKeyConfig])与子商户授权绑定([AlipayIsvChannelMerchant])
/// 组装下发给子应用的通道调用凭证 [AlipaySdkCredential]。
///
/// 服务商代调用模式: appId / 私钥 / 证书取自服务商应用, 应用授权令牌(appAuthToken)取自子商户授权绑定,
/// 子应用据此以服务商身份代子商户发起支付宝请求。
///
/// 沙箱标识读通用通道商户主表 [ChannelMerchant#isSandbox] (创建时按当时产品 activeEnv 固化, 不随产品切换改变),
/// 据此选择对应环境的网关地址, 与 Direct 通道(Yeepay/Ums/Adapay)及
/// [cn.daxpay.open.payment.route.service.runtime.PayRouteService#validateChannelMchEnvMatch] 单一事实源对齐。
///
/// 供服务商支付/同步/关闭策略组装通道调用凭证。
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayIsvConfigAssembler {

    private final AlipayIsvChannelMerchantManager alipayIsvChannelMerchantManager;
    private final AlipayIsvAppManager alipayIsvAppManager;
    private final AlipayIsvAppKeyConfigService alipayIsvAppKeyConfigService;
    private final ChannelMerchantManager channelMerchantManager;

    /// 组装服务商模式的通道调用凭证(下发给子应用)
    ///
    /// @param mchNo 平台商户号(定位子商户授权绑定)
    /// @return 支付宝 SDK 凭证, 字段对齐子应用 AlipaySdkCredential
    public AlipaySdkCredential buildConfig(String mchNo) {
        // 子商户授权绑定(含 appAuthToken)
        AlipayIsvChannelMerchant isvMerchant = alipayIsvChannelMerchantManager.findByMchNo(mchNo)
                .orElseThrow(() -> new DataNotExistException("error.channel.alipay.mchAppNotFound"));
        return assembleCredential(isvMerchant);
    }

    /// 组装服务商模式的通道调用凭证(按通道商户精确定位绑定行)
    ///
    /// 同一平台商户可绑定多个服务商通道商户, 支付/退款/关单/同步/回调必须按订单或请求的通道商户号
    /// 定位授权绑定; 按商户号取首个绑定会把请求落到其他通道商户, 造成资金归属与对账归属错误。
    /// 通道商户号为空时回落 [#buildConfig(String)](存量单/单绑定兼容)。
    ///
    /// @param mchNo        平台商户号(归属校验)
    /// @param channelMchNo 通道商户号(可空)
    /// @return 支付宝 SDK 凭证, 字段对齐子应用 AlipaySdkCredential
    public AlipaySdkCredential buildConfig(String mchNo, String channelMchNo) {
        if (StrUtil.isBlank(channelMchNo)) {
            return buildConfig(mchNo);
        }
        AlipayIsvChannelMerchant isvMerchant = alipayIsvChannelMerchantManager.findByChannelMchNo(channelMchNo)
                .orElseThrow(() -> new DataNotExistException("error.channel.alipay.mchAppNotFound"));
        if (!Objects.equals(isvMerchant.getMchNo(), mchNo)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.alipay.channelMerchantMismatch");
        }
        return assembleCredential(isvMerchant);
    }

    /// 原交易已有服务商签名快照时，只允许使用同一服务商应用的有效授权。
    /// 旧单未存服务商应用，保留按通道商户读取授权的历史行为。
    public AlipaySdkCredential buildOrderConfig(String mchNo, String channelMchNo, String spAppId) {
        var credential = buildConfig(mchNo, channelMchNo);
        if (StrUtil.isNotBlank(spAppId) && !Objects.equals(spAppId, credential.getAliAppId())) {
            // 服务商应用与原交易不一致，禁止切换签名身份
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.payment.alipayMini.signerChanged");
        }
        return credential;
    }

    /// 按子商户授权绑定组装通道凭证
    private AlipaySdkCredential assembleCredential(AlipayIsvChannelMerchant isvMerchant) {
        // 服务商应用(appId 来源)
        AlipayIsvApp isvApp = alipayIsvAppManager.findById(isvMerchant.getIsvAppId())
                .orElseThrow(() -> new DataNotExistException("error.channel.alipay.appNotFound"));
        // 服务商应用密钥/证书配置
        AlipayIsvAppKeyConfig keyConfig = alipayIsvAppKeyConfigService.findByAlipayIsvAppId(isvMerchant.getIsvAppId());

        var credential = new AlipaySdkCredential();
        credential.setAliAppId(isvApp.getAliAppId());
        credential.setPrivateKey(keyConfig.getPrivateKey());
        credential.setAlipayPublicKey(keyConfig.getAlipayPublicKey());
        credential.setAuthType(keyConfig.getAuthType());
        credential.setAppCert(keyConfig.getAppCert());
        credential.setAlipayCert(keyConfig.getAlipayCert());
        credential.setAlipayRootCert(keyConfig.getAlipayRootCert());
        // 应用授权令牌(服务商代子商户调用接口的凭据)
        credential.setAppAuthToken(isvMerchant.getAppAuthToken());
        credential.setQrProductCode(isvMerchant.getQrProductCode());
        // 网关地址(非空时覆盖, 留空由子应用按沙箱标志选择官方/沙箱网关; 联调演练指向模拟网关)
        if (StrUtil.isNotBlank(keyConfig.getServerUrl())) {
            credential.setServerUrl(keyConfig.getServerUrl());
        }
        // 沙箱标识读通用通道商户主表的固化快照(创建时按当时产品 activeEnv 写入, 不随产品切换改变)
        // 单一事实源, 与 Direct 通道 + PayRouteService.validateChannelMchEnvMatch 完全一致
        boolean sandbox = channelMerchantManager.findByChannelMchNo(isvMerchant.getChannelMchNo())
                .map(ChannelMerchant::isSandbox)
                .orElse(false);
        credential.setSandbox(sandbox);
        return credential;
    }
}
