package cn.daxpay.open.channel.sand.check;

import cn.daxpay.open.channel.sand.dao.direct.SandDirectKeyConfigManager;
import cn.daxpay.open.channel.sand.entity.direct.SandDirectKeyConfig;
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

/// # 杉德直连通道商户配置完整性检查器(sand_pay)
///
/// 检查项: `sand_direct_key_config`(按通道商户号+沙箱, 双环境并存)的
/// 杉德商户编号(mid) / 市场产品编码(marketProduct) / 商户 pfx 证书(merchantCertPfx 与
/// merchantCertPassword 合并判定, 有证书无密码同报 MERCHANT_CERT) / 杉德平台公钥证书(sandCert)。
///
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `SandDirectKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class SandConfigChecker implements ChannelMerchantConfigChecker {

    private final SandDirectKeyConfigManager sandDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.SAND_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存)
        Map<String, SandDirectKeyConfig> keyMap = sandDirectKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(SandDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            SandDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            } else {
                // 杉德商户编号
                if (StrUtil.isBlank(key.getMid())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 市场产品编码(QZF/CSDB)
                if (StrUtil.isBlank(key.getMarketProduct())) {
                    missing.add(ChannelConfigFieldEnum.BUSINESS_CODE);
                }
                // 商户 pfx 证书与密码(合并判定, 有证书无密码=缺证书)
                if (StrUtil.isBlank(key.getMerchantCertPfx()) || StrUtil.isBlank(key.getMerchantCertPassword())) {
                    missing.add(ChannelConfigFieldEnum.MERCHANT_CERT);
                }
                // 杉德平台公钥证书
                if (StrUtil.isBlank(key.getSandCert())) {
                    missing.add(ChannelConfigFieldEnum.PLATFORM_CERT);
                }
            }
            resultMap.put(ref.getId(), buildResult(missing));
        }
        return resultMap;
    }

    /// 缺失清单为空即已配置
    private ChannelMerchantConfigCheckResult buildResult(List<ChannelConfigFieldEnum> missing) {
        return missing.isEmpty()
                ? ChannelMerchantConfigCheckResult.configured()
                : ChannelMerchantConfigCheckResult.unconfigured(missing);
    }
}
