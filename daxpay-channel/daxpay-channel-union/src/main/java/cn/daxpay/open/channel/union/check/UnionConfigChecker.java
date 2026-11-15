package cn.daxpay.open.channel.union.check;

import cn.daxpay.open.channel.union.dao.UnionKeyConfigManager;
import cn.daxpay.open.channel.union.entity.UnionKeyConfig;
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

/// # 云闪付(银联 ACP)通道商户配置完整性检查器(union_pay)
///
/// 检查项: `union_key_config`(按通道商户号+沙箱, 双环境并存)的
/// 银联商户号(merId) / 私钥证书(keyPrivateCert 与 keyPrivateCertPwd 合并判定,
/// 有证书无密码同报 MERCHANT_CERT) / 中级证书(acpMiddleCert) / 根证书(acpRootCert);
/// signType/certSign 有固定值不参与判定。
///
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `UnionKeyConfigService.findByChannelMchNoAndSandbox` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class UnionConfigChecker implements ChannelMerchantConfigChecker {

    private final UnionKeyConfigManager unionKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.UNION_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存)
        Map<String, UnionKeyConfig> keyMap = unionKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(UnionKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            UnionKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            } else {
                // 银联商户号
                if (StrUtil.isBlank(key.getMerId())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 私钥证书与密码(合并判定, 有证书无密码=缺证书)
                if (StrUtil.isBlank(key.getKeyPrivateCert()) || StrUtil.isBlank(key.getKeyPrivateCertPwd())) {
                    missing.add(ChannelConfigFieldEnum.MERCHANT_CERT);
                }
                // 中级证书
                if (StrUtil.isBlank(key.getAcpMiddleCert())) {
                    missing.add(ChannelConfigFieldEnum.PLATFORM_CERT);
                }
                // 根证书
                if (StrUtil.isBlank(key.getAcpRootCert())) {
                    missing.add(ChannelConfigFieldEnum.PLATFORM_ROOT_CERT);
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
