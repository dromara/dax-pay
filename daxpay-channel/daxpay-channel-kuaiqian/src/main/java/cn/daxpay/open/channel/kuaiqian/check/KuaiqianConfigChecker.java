package cn.daxpay.open.channel.kuaiqian.check;

import cn.daxpay.open.channel.kuaiqian.dao.direct.KuaiqianDirectKeyConfigManager;
import cn.daxpay.open.channel.kuaiqian.entity.direct.KuaiqianDirectKeyConfig;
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

/// # 快钱通道商户配置完整性检查器(kuaiqian_pay)
///
/// 检查项: `kuaiqian_direct_key_config`(按通道商户号+沙箱双环境并存)的
/// 快钱会员号(memberCode) / 当面付商户号(merchantId) / 当面付终端号(terminalId) /
/// 商户证书(pfx 与密码成对) / 平台证书(platformCert) / SSL 客户端证书(p12 与密码成对);
/// 服务商子账户号(vendorMemberCode)可空不参与判定。
/// 商户证书与 SSL 客户端证书统一报 MERCHANT_CERT 字段码(去重)。
/// 查询走 Manager 批量(lambdaQuery in + sandbox), **绕开**
/// [cn.daxpay.open.channel.kuaiqian.service.direct.KuaiqianDirectKeyConfigService#findByChannelMchNo]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class KuaiqianConfigChecker implements ChannelMerchantConfigChecker {

    private final KuaiqianDirectKeyConfigManager kuaiqianDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.KUAIQIAN_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 双环境并存: 按商户沙箱标志分组, 各自一次批量查询(通道商户号+沙箱定位唯一行)
        Map<String, KuaiqianDirectKeyConfig> keyMap = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> kuaiqianDirectKeyConfigManager
                        .listByChannelMchNos(refs.stream().map(ChannelMerchantRef::getChannelMchNo).toList(), sandbox)
                        .forEach(key -> keyMap.put(key.getChannelMchNo(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            KuaiqianDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 快钱会员号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMemberCode())) {
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            }
            // 当面付商户号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMerchantId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 当面付终端号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getTerminalId())) {
                missing.add(ChannelConfigFieldEnum.TERM_NO);
            }
            // 商户证书(pfx 与密码成对)与 SSL 客户端证书(p12 与密码成对), 统一报 MERCHANT_CERT
            boolean merchantCertMissing = Objects.isNull(key)
                    || StrUtil.isBlank(key.getMerchantCertPfx())
                    || StrUtil.isBlank(key.getMerchantCertPassword());
            boolean sslCertMissing = Objects.isNull(key)
                    || StrUtil.isBlank(key.getSslCertP12())
                    || StrUtil.isBlank(key.getSslCertPassword());
            if (merchantCertMissing || sslCertMissing) {
                missing.add(ChannelConfigFieldEnum.MERCHANT_CERT);
            }
            // 快钱平台证书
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
