package cn.daxpay.open.channel.xingyi.check;

import cn.daxpay.open.channel.xingyi.dao.direct.XingyiDirectKeyConfigManager;
import cn.daxpay.open.channel.xingyi.entity.direct.XingyiDirectKeyConfig;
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

/// # 星驿付直连通道商户配置完整性检查器(xingyi_pay)
///
/// 检查项: `xingyi_direct_key_config`(按通道商户号+沙箱, 双环境并存)的
/// 机构号(agetId) / 星驿付商户号(custId) / 商户公钥(merchantPublicKey, 签名与验签共用)。
///
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `XingyiDirectKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class XingyiConfigChecker implements ChannelMerchantConfigChecker {

    private final XingyiDirectKeyConfigManager xingyiDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.XINGYI_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存)
        Map<String, XingyiDirectKeyConfig> keyMap = xingyiDirectKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(XingyiDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            XingyiDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            } else {
                // 机构号
                if (StrUtil.isBlank(key.getAgetId())) {
                    missing.add(ChannelConfigFieldEnum.PARTNER_ID);
                }
                // 星驿付商户号
                if (StrUtil.isBlank(key.getCustId())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 商户公钥(签名与验签共用)
                if (StrUtil.isBlank(key.getMerchantPublicKey())) {
                    missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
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
