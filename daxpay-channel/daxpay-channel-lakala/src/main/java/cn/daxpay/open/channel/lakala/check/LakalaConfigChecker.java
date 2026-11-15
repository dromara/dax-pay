package cn.daxpay.open.channel.lakala.check;

import cn.daxpay.open.channel.lakala.dao.isv.LakalaIsvChannelMerchantManager;
import cn.daxpay.open.channel.lakala.dao.isv.LakalaIsvKeyConfigManager;
import cn.daxpay.open.channel.lakala.entity.isv.LakalaIsvChannelMerchant;
import cn.daxpay.open.channel.lakala.entity.isv.LakalaIsvKeyConfig;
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

/// # 拉卡拉通道商户配置完整性检查器(lakala_pay / lakala_moss)
///
/// 检查项:
/// 1. 绑定: `lakala_isv_channel_merchant.lakalaMchNo`(拉卡拉商户号, 商户行级, 单环境);
///    lakala_pay 额外要求终端号(termNo), lakala_moss 无终端号不参与判定
/// 2. 服务商密钥: `lakala_isv_key_config`(按 product+沙箱双环境并存, 产品级共享)的
///    应用编号(lklAppId) / 商户私钥(privateKey); lakala_pay 额外要求拉卡拉公钥(publicKey),
///    lakala_moss 公钥可空不参与判定
///
/// 产品级密钥缺失时该产品下所有商户报同样缺失——预期行为, 与产品级 ProductBindingChecker 互补。
/// 查询全部走 Manager 批量, **绕开**
/// [cn.daxpay.open.channel.lakala.service.isv.LakalaIsvKeyConfigService#findByProduct]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class LakalaConfigChecker implements ChannelMerchantConfigChecker {

    private final LakalaIsvChannelMerchantManager lakalaIsvChannelMerchantManager;

    private final LakalaIsvKeyConfigManager lakalaIsvKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.LAKALA_PAY.getCode(), ProductEnum.LAKALA_MOSS.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 绑定一次批量查询(channelMchNo 全局唯一, 一通道商户一行)
        Map<String, LakalaIsvChannelMerchant> bindingMap = lakalaIsvChannelMerchantManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(LakalaIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 产品级服务商密钥(双环境并存): 按商户沙箱标志分组, 各自一次批量查询, 按产品定位
        Map<String, LakalaIsvKeyConfig> keyByProduct = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> lakalaIsvKeyConfigManager
                        .listByProducts(refs.stream().map(ChannelMerchantRef::getProduct).distinct().toList(), sandbox)
                        .forEach(key -> keyByProduct.put(key.getProduct(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            // lakala_pay 才判定终端号与拉卡拉公钥, lakala_moss 不判定
            boolean isLakalaPay = ProductEnum.LAKALA_PAY.getCode().equals(ref.getProduct());
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            LakalaIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
            // 拉卡拉商户号
            if (Objects.isNull(binding) || StrUtil.isBlank(binding.getLakalaMchNo())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 终端号(仅 lakala_pay 要求)
            if (isLakalaPay && (Objects.isNull(binding) || StrUtil.isBlank(binding.getTermNo()))) {
                missing.add(ChannelConfigFieldEnum.TERM_NO);
            }
            // 产品级服务商密钥(缺失时该产品下所有商户同样报缺)
            LakalaIsvKeyConfig key = keyByProduct.get(ref.getProduct());
            // 拉卡拉应用编号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getLklAppId())) {
                missing.add(ChannelConfigFieldEnum.APP_ID);
            }
            // 商户私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            // 拉卡拉公钥(仅 lakala_pay 要求, moss 可空)
            if (isLakalaPay && (Objects.isNull(key) || StrUtil.isBlank(key.getPublicKey()))) {
                missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
