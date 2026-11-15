package cn.daxpay.open.channel.sheng.check;

import cn.daxpay.open.channel.sheng.dao.ShengIsvChannelMerchantManager;
import cn.daxpay.open.channel.sheng.dao.ShengKeyConfigManager;
import cn.daxpay.open.channel.sheng.entity.ShengIsvChannelMerchant;
import cn.daxpay.open.channel.sheng.entity.ShengIsvKeyConfig;
import cn.daxpay.open.channel.sheng.entity.ShengKeyConfig;
import cn.daxpay.open.channel.sheng.service.config.ShengIsvKeyConfigService;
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

/// # 盛付通通道商户配置完整性检查器(sheng_pay + sheng_isv)
///
/// 两产品分表判定:
/// 1. sheng_pay(商户模式): `sheng_key_config`(按通道商户号, 无沙箱)的
///    盛付通商户号(shengMchId) / 商户私钥(merchantPrivateKey) / 盛付通公钥(shengpayPublicKey);
///    sdpAppId 直连场景可空不参与判定
/// 2. sheng_isv(服务商模式): 绑定 `sheng_isv_channel_merchant` 的子商户号(subMchId)与
///    子商户应用 ID(sdpAppId) + 产品级服务商密钥 `sheng_isv_key_config`(按 product 全局一份,
///    走只读 [ShengIsvKeyConfigService#findByProduct], 不存在不落库)的
///    服务商盛付通商户号/私钥/盛付通公钥
///
/// 查询全部走 Manager 批量(lambdaQuery in), 只读无懒建副作用,
/// 绕开 `ShengKeyConfigService.findByChannelMchNo` 的空壳回显场景混淆(本检查只认库中真实行)。
@Component
@RequiredArgsConstructor
public class ShengConfigChecker implements ChannelMerchantConfigChecker {

    private final ShengKeyConfigManager shengKeyConfigManager;
    private final ShengIsvChannelMerchantManager shengIsvChannelMerchantManager;
    private final ShengIsvKeyConfigService shengIsvKeyConfigService;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.SHENG_PAY.getCode(), ProductEnum.SHENG_ISV.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 按产品拆分入参(盛付通商户/服务商两产品分表判定)
        Map<Boolean, List<ChannelMerchantRef>> byDirect = merchants.stream()
                .collect(Collectors.partitioningBy(ref -> ProductEnum.SHENG_PAY.getCode().equals(ref.getProduct())));
        List<ChannelMerchantRef> directRefs = byDirect.getOrDefault(true, List.of());
        List<ChannelMerchantRef> isvRefs = byDirect.getOrDefault(false, List.of());
        // 商户模式密钥按通道商户号一次批量查询(无沙箱, 单环境)
        Map<String, ShengKeyConfig> directKeyMap = directRefs.isEmpty() ? Map.of()
                : shengKeyConfigManager.listByChannelMchNos(
                        directRefs.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(ShengKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 服务商模式绑定行一次批量查询
        Map<String, ShengIsvChannelMerchant> isvBindingMap = isvRefs.isEmpty() ? Map.of()
                : shengIsvChannelMerchantManager.listByChannelMchNos(
                        isvRefs.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(ShengIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 服务商模式产品级密钥单次查询(只读, 不存在不落库)
        ShengIsvKeyConfig isvKey = isvRefs.isEmpty() ? null
                : shengIsvKeyConfigService.findByProduct(ProductEnum.SHENG_ISV.getCode());

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            if (ProductEnum.SHENG_PAY.getCode().equals(ref.getProduct())) {
                // 商户模式: sheng_key_config 判定
                ShengKeyConfig key = directKeyMap.get(ref.getChannelMchNo());
                if (Objects.isNull(key)) {
                    // 密钥配置行缺失: 按首字段报
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                } else {
                    // 盛付通商户号
                    if (StrUtil.isBlank(key.getShengMchId())) {
                        missing.add(ChannelConfigFieldEnum.MCH_NO);
                    }
                    // 商户私钥
                    if (StrUtil.isBlank(key.getMerchantPrivateKey())) {
                        missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
                    }
                    // 盛付通公钥
                    if (StrUtil.isBlank(key.getShengpayPublicKey())) {
                        missing.add(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY);
                    }
                }
            } else {
                // 服务商模式: 绑定行 + 产品级服务商密钥判定
                ShengIsvChannelMerchant binding = isvBindingMap.get(ref.getChannelMchNo());
                // 子商户号(绑定行缺失或未填同报)
                if (Objects.isNull(binding) || StrUtil.isBlank(binding.getSubMchId())) {
                    missing.add(ChannelConfigFieldEnum.SUB_MCH_NO);
                }
                // 子商户应用 ID
                if (Objects.isNull(binding) || StrUtil.isBlank(binding.getSdpAppId())) {
                    missing.add(ChannelConfigFieldEnum.APP_ID);
                }
                if (Objects.isNull(isvKey)) {
                    // 服务商密钥行缺失: 按首字段报
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                } else {
                    // 服务商盛付通商户号
                    if (StrUtil.isBlank(isvKey.getShengMchId())) {
                        missing.add(ChannelConfigFieldEnum.MCH_NO);
                    }
                    // 服务商私钥
                    if (StrUtil.isBlank(isvKey.getMerchantPrivateKey())) {
                        missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
                    }
                    // 盛付通公钥
                    if (StrUtil.isBlank(isvKey.getShengpayPublicKey())) {
                        missing.add(ChannelConfigFieldEnum.PLATFORM_PUBLIC_KEY);
                    }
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
