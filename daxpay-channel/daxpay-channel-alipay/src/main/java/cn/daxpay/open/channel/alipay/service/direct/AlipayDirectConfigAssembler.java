package cn.daxpay.open.channel.alipay.service.direct;

import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectChannelMerchantManager;
import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.code.AlipayDirectAppTypeCode;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppKeyConfig;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectChannelMerchant;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/// # 支付宝直连通道凭证组装器
///
/// 从进件商户对象([AlipayDirectApp] + [AlipayDirectAppKeyConfig])读取密钥/证书,
/// 组装为下发给子应用的通道调用凭证 [AlipaySdkCredential]。
///
/// 沙箱标识直接读通道商户固化的 [AlipayDirectChannelMerchant#isSandbox]
/// (创建时按当时产品 activeEnv 写入, 不随产品切换改变), 据此选择对应环境的密钥与网关地址。
///
/// 支付应用解析优先级：能力关联(仅显式绑定) > 未命中报错(拒绝首个兜底);
/// 转账不走能力关联, 由转账配置([cn.daxpay.open.channel.alipay.entity.direct.AlipayTransferConfig])
/// 显式指定转出应用, 见 [#buildTransferConfig]。
///
/// 供支付策略([cn.daxpay.open.channel.alipay.strategy.direct.AlipayDirectPayStrategy])组装通道调用凭证。
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayDirectConfigAssembler {

    private final AlipayDirectChannelMerchantManager alipayDirectChannelMerchantManager;
    private final AlipayDirectAppKeyConfigService alipayDirectAppKeyConfigService;
    private final AlipayDirectAppCapabilityService alipayDirectAppCapabilityService;
    private final AlipayDirectAppManager alipayDirectAppManager;

    /// 新单的请求 AppId 在 JSAPI 下也可表示未登记的买家小程序。签名使用本通道商户的已登记应用，
    /// 未登记时按支付能力显式绑定选择，订单重入则始终锁定原签名应用。
    public AlipaySdkCredential buildNewPayConfig(NormalPayParam param, String signingSnapshot) {
        String method = StrUtil.blankToDefault(param.getMethod(), param.getCapability());
        boolean jsapi = PayMethodEnum.ALIPAY_JSAPI.getCode().equals(method);
        String requested = param.getChannelAppId();
        String no = param.getChannelMchNo();
        AlipayDirectApp signer;
        if (jsapi && StrUtil.isBlank(signingSnapshot) && StrUtil.isNotBlank(requested)) {
            signer = alipayDirectAppManager.findByChannelMchNoAndAliAppId(no, requested)
                    .orElseGet(() -> resolveApp(param.getMchNo(), no, param.getCapability(), null));
        } else {
            signer = resolveApp(param.getMchNo(), no, param.getCapability(),
                    StrUtil.blankToDefault(signingSnapshot, requested));
        }
        if (!Objects.equals(signer.getMchNo(), param.getMchNo()) || !Objects.equals(signer.getChannelMchNo(), no)) {
            // 签名应用必须属于当前商户和通道商户
            throw new DataNotExistException("error.channel.alipay.mchAppNotFound");
        }
        var credential = assembleCredential(no, signer);
        if (jsapi && StrUtil.isNotBlank(requested)) {
            credential.setMiniAppId(requested);
        }
        if (jsapi && StrUtil.isBlank(credential.getMiniAppId())) {
            // 缺少买家小程序标识，禁止向通道提交空 op_app_id
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.payment.alipayMini.missingAppId");
        }
        return credential;
    }

    /// 已保存签名身份的订单不得在缺失快照时改用当前能力绑定。
    public AlipaySdkCredential buildReplayConfig(String mchNo, String channelMchNo, String capability,
                                                  String signingSnapshot, boolean legacy) {
        if (!legacy && StrUtil.isBlank(signingSnapshot)) {
            // 原交易缺失签名应用
            throw new DataNotExistException("error.channel.alipay.mchAppNotFound");
        }
        var signer = resolveApp(mchNo, channelMchNo, capability, signingSnapshot);
        if (!Objects.equals(signer.getMchNo(), mchNo) || !Objects.equals(signer.getChannelMchNo(), channelMchNo)) {
            // 应用或通道商户迁移后，禁止在原单上使用其他商户的凭证
            throw new DataNotExistException("error.channel.alipay.mchAppNotFound");
        }
        return assembleCredential(channelMchNo, signer);
    }

    /// 组装直连商户的通道调用凭证(下发给子应用)
    ///
    /// @param mchNo         商户号(最终兜底定位应用)
    /// @param channelMchNo  通道商户号(路由回填)
    /// @param capability    支付能力编码(路由回填,用于选择匹配的应用)
    /// @param channelAppId  通道应用 AppId(订单快照或调用方显式指定; 非空时优先于能力关联解析,
    ///                      保证关单/退款/同步/分账与下单使用同一应用, 不随能力关联配置变更漂移)
    /// @return 支付宝 SDK 凭证, 字段对齐子应用 AlipaySdkCredential
    public AlipaySdkCredential buildConfig(String mchNo, String channelMchNo, String capability, String channelAppId) {
        AlipayDirectApp app = resolveApp(mchNo, channelMchNo, capability, channelAppId);
        return assembleCredential(channelMchNo, app);
    }

    /// 组装投诉专用凭证(无能力维度, 取通道商户下首个应用)
    ///
    /// 投诉列表按商家支付宝账号维度查询, 与支付能力/应用选择无关,
    /// 任一已配置应用即可作为 API 调用方(签名身份)。
    /// 应用须归属投诉单所属商户, 否则视为通道商户应用未配置。
    ///
    /// @param mchNo        商户号(归属校验)
    /// @param channelMchNo 通道商户号
    /// @return 支付宝 SDK 凭证
    public AlipaySdkCredential buildComplaintConfig(String mchNo, String channelMchNo) {
        AlipayDirectApp app = alipayDirectAppManager.findFirstByChannelMchNo(channelMchNo)
                // 支付宝: 未配置投诉对应的应用
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.channel.alipay.appNotConfigured", "complaint"));
        if (!Objects.equals(app.getMchNo(), mchNo)) {
            // 支付宝: 未配置投诉对应的应用(应用不属于当前商户)
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.alipay.appNotConfigured", "complaint");
        }
        return assembleCredential(channelMchNo, app);
    }

    /// 组装转账通道调用凭证(转账无能力维度, 按转账配置显式指定的应用)
    ///
    /// @param mchNo        商户号(归属校验)
    /// @param channelMchNo 通道商户号
    /// @param appRefId     转账转出应用引用(alipay_direct_app 主键, 由转账配置绑定)
    /// @return 支付宝 SDK 凭证
    public AlipaySdkCredential buildTransferConfig(String mchNo, String channelMchNo, Long appRefId) {
        AlipayDirectApp app = alipayDirectAppManager.lambdaQuery()
                .eq(AlipayDirectApp::getId, appRefId)
                .oneOpt()
                .orElseThrow(() -> new DataNotExistException("error.channel.alipay.transferAppNotExist"));
        if (!Objects.equals(app.getMchNo(), mchNo)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.alipay.transferAppNotBelong");
        }
        return assembleCredential(channelMchNo, app);
    }

    /// 分账接收方绑定专用凭证组装(无能力维度, 按绑定记录显式指定的应用)
    ///
    /// 支付宝 royalty.relation.bind 不上送 appid, 应用仅作为 API 调用方(签名身份),
    /// 由绑定记录显式指定应用引用, 重新绑定时复用。
    ///
    /// @param mchNo        商户号(归属校验)
    /// @param channelMchNo 通道商户号
    /// @param appRefId     发起绑定的支付宝应用引用(alipay_direct_app 主键)
    /// @return 支付宝 SDK 凭证
    public AlipaySdkCredential buildAllocReceiverConfig(String mchNo, String channelMchNo, Long appRefId) {
        AlipayDirectApp app = alipayDirectAppManager.lambdaQuery()
                .eq(AlipayDirectApp::getId, appRefId)
                .oneOpt()
                // 支付宝: 分账接收方绑定的应用不存在
                .orElseThrow(() -> new DataNotExistException("error.channel.alipay.allocReceiverAppNotExist"));
        if (!Objects.equals(app.getMchNo(), mchNo)) {
            // 支付宝: 分账接收方绑定的应用不属于当前商户
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.alipay.allocReceiverAppNotBelong");
        }
        return assembleCredential(channelMchNo, app);
    }

    /// 按通道商户与应用组装凭证(通道商户沙箱快照 + 应用级密钥)
    AlipaySdkCredential assembleCredential(String channelMchNo, AlipayDirectApp app) {
        AlipayDirectChannelMerchant channelMerchant = alipayDirectChannelMerchantManager.lambdaQuery()
                .eq(AlipayDirectChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt()
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        // 沙箱标识直接读通道商户固化的快照(创建时按当时产品 activeEnv 写入), 据此查对应环境密钥
        boolean sandbox = channelMerchant.isSandbox();
        AlipayDirectAppKeyConfig keyConfig = alipayDirectAppKeyConfigService.findByAlipayDirectAppId(app.getId(), sandbox);

        var credential = new AlipaySdkCredential();
        credential.setAliAppId(app.getAliAppId());
        credential.setQrProductCode(channelMerchant.getQrProductCode());
        // 小程序应用ID: 仅小程序类型应用可作为 JSAPI 支付的 op_app_id(唤起收银台的小程序)
        // 取应用自身ID —— 小程序应用的应用ID即其小程序appId
        if (AlipayDirectAppTypeCode.MINI_PROGRAM.equals(app.getAppType())) {
            credential.setMiniAppId(app.getAliAppId());
        }
        credential.setPrivateKey(keyConfig.getPrivateKey());
        credential.setAlipayPublicKey(keyConfig.getAlipayPublicKey());
        credential.setAuthType(keyConfig.getAuthType());
        credential.setAppCert(keyConfig.getAppCert());
        credential.setAlipayCert(keyConfig.getAlipayCert());
        credential.setAlipayRootCert(keyConfig.getAlipayRootCert());
        // 网关地址(非空时覆盖, 留空由子应用按沙箱标志选择官方/沙箱网关; 联调演练指向模拟网关)
        if (StrUtil.isNotBlank(keyConfig.getServerUrl())) {
            credential.setServerUrl(keyConfig.getServerUrl());
        }
        credential.setSandbox(sandbox);
        return credential;
    }

    /// 解析支付使用的应用（须已装载 mchNo，租户内）
    /// 优先级：显式 channelAppId（订单快照）> 能力关联（仅显式绑定）> 未命中报错（不再首个兜底）
    private AlipayDirectApp resolveApp(String mchNo, String channelMchNo, String capability, String channelAppId) {
        // 显式 appid 定位(订单快照/调用方指定, 同通道商户下 aliAppId 唯一)
        if (StrUtil.isNotBlank(channelAppId)) {
            return alipayDirectAppManager.findByChannelMchNoAndAliAppId(channelMchNo, channelAppId)
                    // 支付宝: 指定 AppId 未配置
                    .orElseThrow(() -> new DataNotExistException("error.channel.alipay.channelAppIdNotFound", channelAppId));
        }
        // 能力关联解析(仅显式绑定)
        Optional<AlipayDirectApp> resolved = alipayDirectAppCapabilityService.resolveApp(channelMchNo, capability);
        if (resolved.isPresent()) {
            return resolved.get();
        }
        // 未命中：不再做通道商户首个/商户号首个兜底，直接报错
        // 支付宝: 未配置该能力对应的应用
        throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                "error.channel.alipay.appNotConfigured", capability);
    }
}
