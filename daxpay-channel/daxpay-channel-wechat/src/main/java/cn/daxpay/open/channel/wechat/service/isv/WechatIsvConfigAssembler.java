package cn.daxpay.open.channel.wechat.service.isv;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.dao.isv.WechatIsvChannelMerchantManager;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvChannelMerchant;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvKeyConfig;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxIsvAppPair;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 微信服务商通道凭证组装器
///
/// 从服务商密钥配置([WechatIsvKeyConfig]) + 特约商户绑定([WechatIsvChannelMerchant])
/// + 主数据应用([WxAppFacade#resolveIsvPair]) 组装通道调用凭证,
/// 下发给子应用构建 WxJava 服务商模式。
///
/// 字段映射(对齐微信支付 V3 服务商接口):
/// - sp_mchid ← [WechatIsvKeyConfig#getWxMchId] (服务商商户号, 全局唯一)
/// - sp_appid ← pair.platform().wxAppId() (平台档应用, 按能力/channelAppId 解析)
/// - sub_mchid ← [WechatIsvChannelMerchant#getSubMchId] (特约商户号)
/// - sub_appid ← 新单指定的子应用或能力绑定的商户应用，使用服务商身份时留空
///
/// 供支付策略([cn.daxpay.open.channel.wechat.strategy.isv])组装通道调用凭证。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatIsvConfigAssembler {

    private final WechatIsvChannelMerchantManager wechatIsvChannelMerchantManager;
    private final WechatIsvKeyConfigService wechatIsvKeyConfigService;
    private final WxAppFacade wxAppFacade;

    /// 查单、关单和退款仅按商户凭证执行，上游请求不携带应用身份。
    ///
    /// @param mchNo         商户号(用于主数据商户档应用定位)
    /// @param channelMchNo  通道商户号(特约商户绑定主键)
    /// @param capability    支付能力编码(用于解析应用)
    /// @param channelAppId  原支付单使用的通道应用
    /// @return 微信 SDK 凭证(服务商模式)
    public WechatSdkCredential buildConfig(String mchNo, String channelMchNo, String capability,
                                           String channelAppId, String spAppId, String subAppId) {
        if (StrUtil.isNotBlank(spAppId)) {
            return buildMerchantCredential(channelMchNo, spAppId, StrUtil.trimToNull(subAppId));
        }
        // 子应用初始化 SDK 要求 wxAppId 非空。仅用于初始化，不据此推断原单的 sp/sub 身份。
        String sdkAppId = channelAppId;
        if (StrUtil.isBlank(sdkAppId)) {
            sdkAppId = wxAppFacade.resolvePaymentPair(mchNo, null, capability, null).platform().wxAppId();
        }
        return buildMerchantCredential(channelMchNo, sdkAppId, null);
    }

    /// 首次支付可按能力选应用，续付只使用原单的服务商与子商户身份。
    public WechatSdkCredential buildPayConfig(String mchNo, String channelMchNo, String capability,
                                              String channelAppId, boolean replay, String lockedSp, String lockedSub) {
        // 仅信任内部订单或授权路由快照。sub 为空也有明确含义，不能从当前绑定补齐。
        if (StrUtil.isNotBlank(lockedSp)) {
            return buildMerchantCredential(channelMchNo, lockedSp, StrUtil.trimToNull(lockedSub));
        }
        if (replay || StrUtil.isNotBlank(lockedSub)) {
            // 微信服务商支付缺少原签名应用，禁止按现有绑定猜测应用身份。
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.payment.wx.appNotFound");
        }
        // 主数据: platform(sp) 必填 + merchant(sub) 可选（产品级平台默认绑）
        if (StrUtil.isNotBlank(channelAppId)) {
            // 只按产品和能力取服务商应用，跳过子应用绑定及查档。授权仍须加载完整应用档案。
            String spAppId = wxAppFacade.resolvePaymentPair(mchNo, null, capability, null).platform().wxAppId();
            return buildMerchantCredential(channelMchNo, spAppId, channelAppId.equals(spAppId) ? null : channelAppId);
        }
        WxIsvAppPair pair = wxAppFacade.resolvePaymentPair(mchNo, channelMchNo, capability, null);
        String subAppId = Objects.nonNull(pair.merchant()) ? pair.merchant().wxAppId() : null;
        return buildMerchantCredential(channelMchNo, pair.platform().wxAppId(), subAppId);
    }

    private WechatSdkCredential buildMerchantCredential(String channelMchNo, String wxAppId, String subAppId) {
        // 服务商密钥(全局唯一, 含 sp_mchid 与证书; 缺失或关键字段为空时 fail-fast)
        WechatIsvKeyConfig keyConfig = wechatIsvKeyConfigService.getByProductForPay(ProductEnum.WECHAT_ISV.getCode());
        // 特约商户绑定(取 sub_mchid)
        // 支付/回调须已装载 mchNo，通道商户走租户内查询
        WechatIsvChannelMerchant channelMerchant = wechatIsvChannelMerchantManager.findByChannelMchNo(channelMchNo)
                // 微信: 通道商户配置不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        return this.assemble(wxAppId, subAppId, keyConfig, channelMerchant);
    }

    /// 回调专用凭证组装(不解析应用)
    ///
    /// 回调验签+解密仅需 apiKeyV3 与平台证书, 不依赖 sp_appid/sub_appid。
    /// 故不查应用主数据, sp_appid/sub_appid 留空, 只装载密钥与特约商户号。
    /// 回调为 @IgnoreAuth, mchNo 来自 URL, 故显式校验通道商户归属(拦截器已 fail-closed, 此为防御性双保险)。
    public WechatSdkCredential buildCallbackConfig(String mchNo, String channelMchNo) {
        // 服务商密钥(全局唯一, 含 sp_mchid 与证书; 缺失或关键字段为空时 fail-fast)
        WechatIsvKeyConfig keyConfig = wechatIsvKeyConfigService.getByProductForPay(ProductEnum.WECHAT_ISV.getCode());
        // 特约商户绑定(取 sub_mchid)
        // 支付/回调须已装载 mchNo，通道商户走租户内查询
        WechatIsvChannelMerchant channelMerchant = wechatIsvChannelMerchantManager.findByChannelMchNo(channelMchNo)
                // 微信: 通道商户配置不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        this.assertOwnsMchNo(channelMerchant, mchNo);
        return this.assemble(null, null, keyConfig, channelMerchant);
    }

    /// 投诉专用凭证组装(不解析应用)
    ///
    /// 微信商户投诉 v2 仅按商户号 + API 密钥/证书识别商户身份, 不读 sp_appid/sub_appid,
    /// 故与回调场景同款口径: 不查应用主数据, 只装载服务商密钥与特约商户号(subMchId 必带);
    /// 同步/回复均携带投诉单的 mchNo, 显式校验通道商户归属避免跨商户组装凭证。
    ///
    /// @param mchNo        商户号(归属校验)
    /// @param channelMchNo 通道商户号(特约商户绑定定位)
    /// @return 微信 SDK 凭证(服务商模式), sp_appid/sub_appid 留空, subMchId 已填充
    public WechatSdkCredential buildComplaintConfig(String mchNo, String channelMchNo) {
        // 投诉不依赖应用配置, 复用回调凭证口径(服务商密钥 + 特约商户号 + 归属校验)
        return this.buildCallbackConfig(mchNo, channelMchNo);
    }

    /// 服务商级投诉回调凭证组装(不绑定特约商户)
    ///
    /// 服务商投诉通知地址是服务商维度(一个服务商一个地址, 收全部子商户推送),
    /// 验签解密与按 complaint_id 查详情都不需要 sub_mchid; 因此只装载服务商密钥。
    ///
    /// @return 微信 SDK 凭证(服务商模式, subMchId/subAppId 留空)
    public WechatSdkCredential buildIsvComplaintCallbackConfig() {
        // 服务商密钥(全局唯一, 含 sp_mchid 与证书; 缺失或关键字段为空时 fail-fast)
        WechatIsvKeyConfig keyConfig = wechatIsvKeyConfigService.getByProductForPay(ProductEnum.WECHAT_ISV.getCode());
        return this.assemble(null, null, keyConfig, null);
    }

    /// 分账接收方绑定专用凭证组装(不经 capability, 显式指定 sp/sub 应用)
    ///
    /// 接收方绑定无支付能力维度, 微信 V3 服务商 receivers/add 要求 sp_appid(必填)
    /// 与 sub_appid(可选), 故由绑定记录显式指定:
    /// - spAppId: 经 [WxAppFacade#resolveIsvPair] 显式解析, 须命中平台档(服务商应用)
    /// - subAppId: 直接使用绑定记录中的子应用 AppId，PERSONAL_SUB_OPENID 必填
    ///
    /// @param mchNo        商户号(商户档应用隔离条件)
    /// @param channelMchNo 通道商户号(特约商户绑定定位)
    /// @param spAppId      服务商(平台档)应用 appid
    /// @param subAppId     子商户(商户档)应用 appid, 可空
    /// @return 微信 SDK 凭证(服务商模式, sp/sub 应用已填充)
    public WechatSdkCredential buildAllocReceiverConfig(String mchNo, String channelMchNo, String spAppId,
                                                        String subAppId) {
        // 服务商密钥(全局唯一, 含 sp_mchid 与证书; 缺失或关键字段为空时 fail-fast)
        WechatIsvKeyConfig keyConfig = wechatIsvKeyConfigService.getByProductForPay(ProductEnum.WECHAT_ISV.getCode());
        // 特约商户绑定(取 sub_mchid)
        WechatIsvChannelMerchant channelMerchant = wechatIsvChannelMerchantManager.findByChannelMchNo(channelMchNo)
                // 微信: 通道商户配置不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        // sp 应用: 显式解析, 须命中平台档(命中商户档时 platform 为空将报「未配置平台应用」)
        WxIsvAppPair pair = wxAppFacade.resolveIsvPair(mchNo, channelMchNo, null, spAppId,
                ProductEnum.WECHAT_ISV.getCode());
        // 保留绑定时的子应用，空白表示绑定时未指定子应用
        String resolvedSubAppId = StrUtil.blankToDefault(subAppId, null);
        return this.assemble(pair.platform().wxAppId(), resolvedSubAppId, keyConfig, channelMerchant);
    }

    /// 校验通道商户归属(回调无认证场景的防御性双保险)
    private void assertOwnsMchNo(WechatIsvChannelMerchant channelMerchant, String mchNo) {
        if (!Objects.equals(channelMerchant.getMchNo(), mchNo)) {
            // 微信: 通道商户不存在或与商户号不匹配
            throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.payment.wx.channelMerchantMismatch");
        }
    }

    /// 组装通道调用凭证(sp_appid/sub_appid + 服务商密钥 + 特约商户绑定)
    private WechatSdkCredential assemble(String spAppId, String subAppId, WechatIsvKeyConfig keyConfig,
                                         WechatIsvChannelMerchant channelMerchant) {
        WechatSdkCredential credential = new WechatSdkCredential();
        // 服务商身份(sp_mchid / sp_appid)
        credential.setWxMchId(keyConfig.getWxMchId());
        credential.setWxAppId(spAppId);
        // 特约商户身份(sub_mchid / sub_appid), 服务商级回调场景不绑定特约商户
        if (Objects.nonNull(channelMerchant)) {
            credential.setSubMchId(channelMerchant.getSubMchId());
        }
        credential.setSubAppId(subAppId);
        // 服务商密钥与证书
        credential.setApiKeyV3(keyConfig.getApiKeyV3());
        credential.setPrivateKey(keyConfig.getPrivateKey());
        credential.setPrivateCert(keyConfig.getPrivateCert());
        credential.setCertSerialNo(keyConfig.getCertSerialNo());
        // 支付公钥新模式(为空则子应用走平台证书模式)
        credential.setPublicKey(keyConfig.getPublicKey());
        credential.setPublicKeyId(keyConfig.getPublicKeyId());
        // API域名(非空时覆盖, 留空由子应用使用官方 api.mch.weixin.qq.com; 联调演练指向模拟网关)
        if (StrUtil.isNotBlank(keyConfig.getApiHostUrl())) {
            credential.setApiHostUrl(keyConfig.getApiHostUrl());
        }
        return credential;
    }
}
