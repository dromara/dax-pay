package cn.daxpay.open.channel.jlpay.check;

import cn.daxpay.open.channel.jlpay.dao.direct.JlpayDirectKeyConfigManager;
import cn.daxpay.open.channel.jlpay.entity.direct.JlpayDirectKeyConfig;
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

/// # 嘉联通道商户配置完整性检查器(jl_pay)
///
/// 检查项: `jlpay_direct_key_config`(按通道商户号+沙箱双环境并存)的
/// 开放平台应用 appid(appId) / 商户号(mchId) / 终端号(termNo) /
/// 商户 SM2 私钥(merchantPrivateKey) / 嘉联平台 SM2 公钥(platformPublicKey)。
/// 查询走 Manager 批量(lambdaQuery in + sandbox), **绕开**
/// [cn.daxpay.open.channel.jlpay.service.direct.JlpayDirectKeyConfigService#findByChannelMchNo]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class JlpayConfigChecker implements ChannelMerchantConfigChecker {

    private final JlpayDirectKeyConfigManager jlpayDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.JL_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 双环境并存: 按商户沙箱标志分组, 各自一次批量查询(通道商户号+沙箱定位唯一行)
        Map<String, JlpayDirectKeyConfig> keyMap = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> jlpayDirectKeyConfigManager
                        .listByChannelMchNos(refs.stream().map(ChannelMerchantRef::getChannelMchNo).toList(), sandbox)
                        .forEach(key -> keyMap.put(key.getChannelMchNo(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            JlpayDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 嘉联开放平台应用 appid
            if (Objects.isNull(key) || StrUtil.isBlank(key.getAppId())) {
                missing.add(ChannelConfigFieldEnum.APP_ID);
            }
            // 嘉联商户号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMchId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 嘉联终端号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getTermNo())) {
                missing.add(ChannelConfigFieldEnum.TERM_NO);
            }
            // 商户 SM2 私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMerchantPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            // 嘉联平台 SM2 公钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPlatformPublicKey())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
