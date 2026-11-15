package cn.daxpay.open.channel.hkrt.check;

import cn.daxpay.open.channel.hkrt.dao.isv.HkrtIsvChannelMerchantManager;
import cn.daxpay.open.channel.hkrt.dao.isv.HkrtIsvKeyConfigManager;
import cn.daxpay.open.channel.hkrt.entity.isv.HkrtIsvChannelMerchant;
import cn.daxpay.open.channel.hkrt.entity.isv.HkrtIsvKeyConfig;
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

/// # 海科融通通道商户配置完整性检查器(hkrt_pay)
///
/// 检查项:
/// 1. 绑定: `hkrt_isv_channel_merchant` 的 merchNo(海科商户号)/pn(SAAS 终端号, 商户行级, 单环境)
/// 2. 服务商密钥: `hkrt_isv_key_config`(按 product+沙箱双环境并存, 产品级共享)的
///    服务商编号(agentNo) 与 接入标识+签名密钥(accessId+accessKey 成对判定)
///
/// 产品级密钥缺失时该产品下所有商户报同样缺失——预期行为, 与产品级 ProductBindingChecker 互补。
/// 查询全部走 Manager 批量, **绕开**
/// [cn.daxpay.open.channel.hkrt.service.isv.HkrtIsvKeyConfigService#findByProduct]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class HkrtConfigChecker implements ChannelMerchantConfigChecker {

    private final HkrtIsvChannelMerchantManager hkrtIsvChannelMerchantManager;

    private final HkrtIsvKeyConfigManager hkrtIsvKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.HKRT_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 绑定一次批量查询(channelMchNo 全局唯一, 一通道商户一行)
        Map<String, HkrtIsvChannelMerchant> bindingMap = hkrtIsvChannelMerchantManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(HkrtIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 产品级服务商密钥(双环境并存): 按商户沙箱标志分组, 各自一次批量查询, 按产品定位
        Map<String, HkrtIsvKeyConfig> keyByProduct = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> hkrtIsvKeyConfigManager
                        .listByProducts(refs.stream().map(ChannelMerchantRef::getProduct).distinct().toList(), sandbox)
                        .forEach(key -> keyByProduct.put(key.getProduct(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            HkrtIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 海科商户号
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getMerchNo())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // SAAS 终端号
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getPn())) {
                missing.add(ChannelConfigFieldEnum.TERM_NO);
            }
            // 产品级服务商密钥(缺失时该产品下所有商户同样报缺)
            HkrtIsvKeyConfig key = keyByProduct.get(ref.getProduct());
            // 服务商编号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getAgentNo())) {
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            }
            // 接入标识+签名密钥(成对, 缺一即视为未配置)
            if (Objects.isNull(key)
                    || StrUtil.isBlank(key.getAccessId())
                    || StrUtil.isBlank(key.getAccessKey())) {
                missing.add(ChannelConfigFieldEnum.ACCESS_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
