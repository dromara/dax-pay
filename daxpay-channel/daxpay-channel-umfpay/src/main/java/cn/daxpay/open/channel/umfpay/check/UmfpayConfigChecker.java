package cn.daxpay.open.channel.umfpay.check;

import cn.daxpay.open.channel.umfpay.dao.direct.UmfpayDirectKeyConfigManager;
import cn.daxpay.open.channel.umfpay.entity.direct.UmfpayDirectKeyConfig;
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

/// # 联动优势直连通道商户配置完整性检查器(umf_pay)
///
/// 检查项: `umfpay_direct_key_config`(按通道商户号+沙箱, 双环境并存)的
/// 联动优势商户号(merId) / 商户私钥(merchantPrivateKey) / 联动优势平台公钥(platformPublicKey)。
///
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `UmfpayDirectKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class UmfpayConfigChecker implements ChannelMerchantConfigChecker {

    private final UmfpayDirectKeyConfigManager umfpayDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.UMF_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存)
        Map<String, UmfpayDirectKeyConfig> keyMap = umfpayDirectKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(UmfpayDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            UmfpayDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            } else {
                // 联动优势商户号
                if (StrUtil.isBlank(key.getMerId())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 商户私钥
                if (StrUtil.isBlank(key.getMerchantPrivateKey())) {
                    missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
                }
                // 联动优势平台公钥
                if (StrUtil.isBlank(key.getPlatformPublicKey())) {
                    missing.add(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY);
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
