package cn.daxpay.open.channel.hmpay.check;

import cn.daxpay.open.channel.hmpay.dao.isv.HmpayIsvChannelMerchantManager;
import cn.daxpay.open.channel.hmpay.dao.isv.HmpayIsvKeyConfigManager;
import cn.daxpay.open.channel.hmpay.entity.isv.HmpayIsvChannelMerchant;
import cn.daxpay.open.channel.hmpay.entity.isv.HmpayIsvKeyConfig;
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

/// # 河马付通道商户配置完整性检查器(hm_pay)
///
/// 检查项:
/// 1. 绑定: `hmpay_isv_channel_merchant` 的 merchantNo(杉德商户号)/storeId(门店号, 商户行级, 单环境)
/// 2. 服务商密钥: `hmpay_isv_key_config`(按 product+沙箱双环境并存, 产品级共享)的
///    杉德代理号(sandAppId) / 商户私钥(privateKey) / 杉德公钥(publicKey)
///
/// 产品级密钥缺失时该产品下所有商户报同样缺失——预期行为, 与产品级 ProductBindingChecker 互补。
/// 查询全部走 Manager 批量, **绕开**
/// [cn.daxpay.open.channel.hmpay.service.isv.HmpayIsvKeyConfigService#findByProduct]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class HmpayConfigChecker implements ChannelMerchantConfigChecker {

    private final HmpayIsvChannelMerchantManager hmpayIsvChannelMerchantManager;

    private final HmpayIsvKeyConfigManager hmpayIsvKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.HM_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 绑定一次批量查询(channelMchNo 全局唯一, 一通道商户一行)
        Map<String, HmpayIsvChannelMerchant> bindingMap = hmpayIsvChannelMerchantManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(HmpayIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 产品级服务商密钥(双环境并存): 按商户沙箱标志分组, 各自一次批量查询, 按产品定位
        Map<String, HmpayIsvKeyConfig> keyByProduct = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> hmpayIsvKeyConfigManager
                        .listByProducts(refs.stream().map(ChannelMerchantRef::getProduct).distinct().toList(), sandbox)
                        .forEach(key -> keyByProduct.put(key.getProduct(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            HmpayIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 杉德商户编号
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getMerchantNo())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 门店号
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getStoreId())) {
                missing.add(ChannelConfigFieldEnum.STORE_ID);
            }
            // 产品级服务商密钥(缺失时该产品下所有商户同样报缺)
            HmpayIsvKeyConfig key = keyByProduct.get(ref.getProduct());
            // 杉德代理号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getSandAppId())) {
                missing.add(ChannelConfigFieldEnum.APP_ID);
            }
            // 商户私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            // 杉德公钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPublicKey())) {
                missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
