package cn.daxpay.open.channel.longpay.check;

import cn.daxpay.open.channel.longpay.dao.direct.LongpayDirectKeyConfigManager;
import cn.daxpay.open.channel.longpay.entity.direct.LongpayDirectKeyConfig;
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

/// # 建行龙支付直连通道商户配置完整性检查器(long_pay)
///
/// 检查项: `long_pay_direct_key_config`(按通道商户号+沙箱, 双环境并存)的
/// 建行商户号(merchantId) / 柜台号(posId) / 分行号(branchId) / 柜台公钥(merchantPublicKey) /
/// 建行公钥(ccbPublicKey) 五件套。
///
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `LongpayDirectKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class LongpayConfigChecker implements ChannelMerchantConfigChecker {

    private final LongpayDirectKeyConfigManager longpayDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.LONG_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存)
        Map<String, LongpayDirectKeyConfig> keyMap = longpayDirectKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(LongpayDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            LongpayDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            } else {
                // 建行商户号
                if (StrUtil.isBlank(key.getMerchantId())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 建行柜台号
                if (StrUtil.isBlank(key.getPosId())) {
                    missing.add(ChannelConfigFieldEnum.TERM_NO);
                }
                // 建行分行号
                if (StrUtil.isBlank(key.getBranchId())) {
                    missing.add(ChannelConfigFieldEnum.PARTNER_ID);
                }
                // 柜台公钥(请求 MD5 摘要用)
                if (StrUtil.isBlank(key.getMerchantPublicKey())) {
                    missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
                }
                // 建行公钥(异步通知验签用)
                if (StrUtil.isBlank(key.getCcbPublicKey())) {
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
