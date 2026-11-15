package cn.daxpay.open.channel.cpcn.check;

import cn.daxpay.open.channel.cpcn.dao.direct.CpcnDirectKeyConfigManager;
import cn.daxpay.open.channel.cpcn.entity.direct.CpcnDirectKeyConfig;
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

/// # 中金通道商户配置完整性检查器(cpcn_pay)
///
/// 检查项: `cpcn_direct_key_config`(按通道商户号+沙箱双环境并存)的
/// 中金机构编号(institutionId) / 网关地址(gatewayUrl) / 商户证书(pfx 与密码成对判定) /
/// 中金平台证书(platformCert); 指定分账子商户号(appointMerchantIds)可空不参与判定。
/// 查询走 Manager 批量(lambdaQuery in + sandbox), **绕开**
/// [cn.daxpay.open.channel.cpcn.service.direct.CpcnDirectKeyConfigService#findByChannelMchNo]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class CpcnConfigChecker implements ChannelMerchantConfigChecker {

    private final CpcnDirectKeyConfigManager cpcnDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.CPCN_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 双环境并存: 按商户沙箱标志分组, 各自一次批量查询(通道商户号+沙箱定位唯一行)
        Map<String, CpcnDirectKeyConfig> keyMap = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> cpcnDirectKeyConfigManager
                        .listByChannelMchNos(refs.stream().map(ChannelMerchantRef::getChannelMchNo).toList(), sandbox)
                        .forEach(key -> keyMap.put(key.getChannelMchNo(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            CpcnDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 中金机构编号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getInstitutionId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 中金网关地址(开户下发, 无统一公开网关)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getGatewayUrl())) {
                missing.add(ChannelConfigFieldEnum.GATEWAY_URL);
            }
            // 商户证书(pfx 内容与密码成对, 缺一即视为未配置)
            if (Objects.isNull(key)
                    || StrUtil.isBlank(key.getMerchantCertPfx())
                    || StrUtil.isBlank(key.getMerchantCertPassword())) {
                missing.add(ChannelConfigFieldEnum.MERCHANT_CERT);
            }
            // 中金平台证书
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPlatformCert())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_CERT);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
