package cn.daxpay.open.channel.yeepay.check;

import cn.daxpay.open.channel.yeepay.dao.direct.YeepayDirectKeyConfigManager;
import cn.daxpay.open.channel.yeepay.entity.direct.YeepayDirectKeyConfig;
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

/// # 易宝直连通道商户配置完整性检查器(yee_pay)
///
/// 检查项: `yeepay_direct_key_config`(按通道商户号+沙箱, 双环境并存)的
/// 易宝商户号(merchantNo) / 通道应用 AppKey(appKey) / 商户私钥(privateKey);
/// yopPublicKey(验签走 SDK 内置平台证书)/wxAppId/wxAppSecret 为可选项, 不参与判定。
///
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `YeepayDirectKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class YeepayConfigChecker implements ChannelMerchantConfigChecker {

    private final YeepayDirectKeyConfigManager yeepayDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.YEE_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存)
        Map<String, YeepayDirectKeyConfig> keyMap = yeepayDirectKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(YeepayDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            YeepayDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            } else {
                // 易宝商户号
                if (StrUtil.isBlank(key.getMerchantNo())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 通道应用 AppKey
                if (StrUtil.isBlank(key.getAppKey())) {
                    missing.add(ChannelConfigFieldEnum.API_KEY);
                }
                // 商户私钥
                if (StrUtil.isBlank(key.getPrivateKey())) {
                    missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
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
