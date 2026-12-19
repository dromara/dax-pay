package cn.daxpay.open.channel.alipay.check;

import cn.daxpay.open.channel.alipay.code.AlipayCode;
import cn.daxpay.open.channel.alipay.dao.isv.AlipayIsvAppKeyConfigManager;
import cn.daxpay.open.channel.alipay.dao.isv.AlipayIsvChannelMerchantManager;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvAppKeyConfig;
import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvChannelMerchant;
import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigChecker;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 支付宝服务商通道商户配置完整性检查器(alipay_isv)
///
/// 检查项:
/// 1. 绑定: `alipay_isv_channel_merchant` 的 isvAppId(关联服务商应用)/alipayUserId(子商户 PID)/
///    appAuthToken(应用授权令牌)。appAuthToken 为空属「先建绑定后扫码授权」的正常中间态,
///    照实报 AUTH_TOKEN 缺失, 不做特殊豁免
/// 2. 服务商应用密钥: `alipay_isv_app_key_config`(按 isvAppId, 应用级, 懒建默认行 authType=公钥模式全空,
///    **有行不等于已配置**), 公钥模式需 alipayPublicKey+privateKey, 证书模式需
///    privateKey+appCert+alipayCert+alipayRootCert
///
/// 查询全部走 Manager 批量(lambdaQuery in), 只读无懒建副作用。
@Component
@RequiredArgsConstructor
public class AlipayIsvConfigChecker implements ChannelMerchantConfigChecker {

    private final AlipayIsvChannelMerchantManager alipayIsvChannelMerchantManager;
    private final AlipayIsvAppKeyConfigManager alipayIsvAppKeyConfigManager;

    @Override
    public List<String> findByUpstream(String mchNo, String keyword) {
        return alipayIsvChannelMerchantManager.lambdaQuery()
                .eq(StrUtil.isNotBlank(mchNo), AlipayIsvChannelMerchant::getMchNo, mchNo)
                .like(AlipayIsvChannelMerchant::getAlipayUserId, keyword)
                .list().stream().map(AlipayIsvChannelMerchant::getChannelMchNo).toList();
    }

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.ALIPAY_ISV.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 绑定一次批量查询; 服务商应用密钥按绑定引用的应用 ID 一次批量查询
        Map<String, AlipayIsvChannelMerchant> bindingMap = alipayIsvChannelMerchantManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(AlipayIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        List<Long> isvAppIds = bindingMap.values().stream()
                .map(AlipayIsvChannelMerchant::getIsvAppId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, AlipayIsvAppKeyConfig> keyByAppId = isvAppIds.isEmpty() ? Map.of()
                : alipayIsvAppKeyConfigManager.listByIsvAppIds(isvAppIds).stream()
                .collect(Collectors.toMap(AlipayIsvAppKeyConfig::getAlipayIsvAppId, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            AlipayIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            if (Objects.isNull(binding)) {
                // 绑定行缺失: 服务商应用/子商户 PID/授权令牌全部视为未配置
                missing.add(ChannelConfigFieldEnum.ISV_APP_ID);
                missing.add(ChannelConfigFieldEnum.MCH_NO);
                missing.add(ChannelConfigFieldEnum.AUTH_TOKEN);
            } else {
                // 服务商应用
                if (Objects.isNull(binding.getIsvAppId())) {
                    missing.add(ChannelConfigFieldEnum.ISV_APP_ID);
                }
                // 子商户 PID
                if (StrUtil.isBlank(binding.getAlipayUserId())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 应用授权令牌(扫码授权前为空, 正常中间态, 照实报告)
                if (StrUtil.isBlank(binding.getAppAuthToken())) {
                    missing.add(ChannelConfigFieldEnum.AUTH_TOKEN);
                }
                // 服务商应用密钥(按认证模式逐字段判定)
                missing.addAll(keyMissing(Objects.isNull(binding.getIsvAppId())
                        ? null
                        : keyByAppId.get(binding.getIsvAppId())));
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
            resultMap.get(ref.getId()).setUpstreamMchNo(binding == null ? null : binding.getAlipayUserId());
        }
        return resultMap;
    }

    /// 按认证模式判定单个服务商应用密钥配置的缺失清单(无密钥行按默认公钥模式全缺处理)
    private static List<ChannelConfigFieldEnum> keyMissing(AlipayIsvAppKeyConfig key) {
        if (Objects.isNull(key)) {
            return List.of(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY, ChannelConfigFieldEnum.PRIVATE_KEY);
        }
        List<ChannelConfigFieldEnum> missing = new ArrayList<>();
        if (AlipayCode.AuthType.AUTH_TYPE_CERT.equals(key.getAuthType())) {
            // 证书模式: 私钥 + 应用公钥证书 + 平台公钥证书 + 平台根证书
            if (StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            if (StrUtil.isBlank(key.getAppCert())) {
                missing.add(ChannelConfigFieldEnum.MERCHANT_CERT);
            }
            if (StrUtil.isBlank(key.getAlipayCert())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_CERT);
            }
            if (StrUtil.isBlank(key.getAlipayRootCert())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_ROOT_CERT);
            }
        } else {
            // 公钥模式(默认): 支付宝公钥 + 应用私钥
            if (StrUtil.isBlank(key.getAlipayPublicKey())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY);
            }
            if (StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
        }
        return missing;
    }
}
