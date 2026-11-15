package cn.daxpay.open.channel.fubei.check;

import cn.daxpay.open.channel.fubei.dao.direct.FubeiDirectKeyConfigManager;
import cn.daxpay.open.channel.fubei.entity.direct.FubeiDirectKeyConfig;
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

/// # 付呗通道商户配置完整性检查器(fubei_pay)
///
/// 检查项: `fubei_direct_key_config`(按通道商户号+沙箱双环境并存)的
/// 开放平台应用 ID(appId) / 商户 ID(merchantId) / 门店 ID(storeId) / 接口密钥(appSecret)。
/// 查询走 Manager 批量(lambdaQuery in + sandbox), **绕开**
/// [cn.daxpay.open.channel.fubei.service.direct.FubeiDirectKeyConfigService#findByChannelMchNo]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class FubeiConfigChecker implements ChannelMerchantConfigChecker {

    private final FubeiDirectKeyConfigManager fubeiDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.FUBEI_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 双环境并存: 按商户沙箱标志分组, 各自一次批量查询(通道商户号+沙箱定位唯一行)
        Map<String, FubeiDirectKeyConfig> keyMap = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> fubeiDirectKeyConfigManager
                        .listByChannelMchNos(refs.stream().map(ChannelMerchantRef::getChannelMchNo).toList(), sandbox)
                        .forEach(key -> keyMap.put(key.getChannelMchNo(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            FubeiDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 付呗开放平台应用 ID
            if (Objects.isNull(key) || StrUtil.isBlank(key.getAppId())) {
                missing.add(ChannelConfigFieldEnum.APP_ID);
            }
            // 付呗商户 ID(服务商形态)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMerchantId())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 付呗门店 ID(交易必传)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getStoreId())) {
                missing.add(ChannelConfigFieldEnum.STORE_ID);
            }
            // 接口密钥(MD5 签名与回调验签共用)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getAppSecret())) {
                missing.add(ChannelConfigFieldEnum.APP_SECRET);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
