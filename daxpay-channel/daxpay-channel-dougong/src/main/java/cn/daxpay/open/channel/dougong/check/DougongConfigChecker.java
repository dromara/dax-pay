package cn.daxpay.open.channel.dougong.check;

import cn.daxpay.open.channel.dougong.dao.isv.DougongIsvChannelMerchantManager;
import cn.daxpay.open.channel.dougong.dao.isv.DougongIsvKeyConfigManager;
import cn.daxpay.open.channel.dougong.entity.isv.DougongIsvChannelMerchant;
import cn.daxpay.open.channel.dougong.entity.isv.DougongIsvKeyConfig;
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

/// # 斗拱通道商户配置完整性检查器(dougong_pay / huifu_ecny)
///
/// 检查项:
/// 1. 绑定: `dougong_isv_channel_merchant.merchantNo`(汇付商户号, 商户行级, 单环境)
/// 2. 服务商密钥: `dougong_isv_key_config`(按 product, 产品级共享, 单环境)的
///    系统 ID(sysId) / 产品号(productId) / 商户私钥(privateKey) / 斗拱公钥(dgPublicKey)
///
/// 产品级密钥缺失时该产品下所有商户报同样缺失——预期行为, 与产品级 ProductBindingChecker 互补。
/// 查询全部走 Manager 批量, **绕开**
/// [cn.daxpay.open.channel.dougong.service.isv.DougongIsvKeyConfigService#findByProduct]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class DougongConfigChecker implements ChannelMerchantConfigChecker {

    private final DougongIsvChannelMerchantManager dougongIsvChannelMerchantManager;

    private final DougongIsvKeyConfigManager dougongIsvKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.DOUGONG_PAY.getCode(), ProductEnum.HUIFU_ECNY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 绑定一次批量查询(channelMchNo 全局唯一, 一通道商户一行)
        Map<String, DougongIsvChannelMerchant> bindingMap = dougongIsvChannelMerchantManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(DougongIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 产品级服务商密钥(单环境): 按入参产品码一次批量查询, 按产品定位
        Map<String, DougongIsvKeyConfig> keyByProduct = dougongIsvKeyConfigManager
                .listByProducts(merchants.stream().map(ChannelMerchantRef::getProduct).distinct().toList()).stream()
                .collect(Collectors.toMap(DougongIsvKeyConfig::getProduct, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            DougongIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 汇付商户号(绑定行缺失视为未配置)
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getMerchantNo())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 产品级服务商密钥(缺失时该产品下所有商户同样报缺)
            DougongIsvKeyConfig key = keyByProduct.get(ref.getProduct());
            // 服务商系统 ID
            if (Objects.isNull(key) || StrUtil.isBlank(key.getSysId())) {
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            }
            // 产品号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getProductId())) {
                missing.add(ChannelConfigFieldEnum.APP_ID);
            }
            // 商户私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            // 斗拱公钥(验签用)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getDgPublicKey())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
