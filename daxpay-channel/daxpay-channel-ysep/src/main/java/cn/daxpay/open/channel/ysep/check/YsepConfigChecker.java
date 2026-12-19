package cn.daxpay.open.channel.ysep.check;

import cn.daxpay.open.channel.ysep.dao.YsepKeyConfigManager;
import cn.daxpay.open.channel.ysep.entity.YsepKeyConfig;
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

/// # 银盛通道商户配置完整性检查器(ysep_pay + yseqt_pay)
///
/// 两产品共用 `ysep_key_config`(通道商户号全局唯一, 行内 product 字段表达产品归属,
/// 无沙箱), 判定: 发起方商户号(sponsorMchNo) / 收款商户号(payeeMchNo) /
/// 商户私钥证书(merchantCertPfx 与 merchantCertPassword 合并判定, 有证书无密码同报
/// MERCHANT_CERT) / 银盛平台公钥证书(ysepayPublicCert); ysep_pay 额外判
/// 业务代码(businessCode, 银盛后台分配), yseqt_pay 不使用不判。
///
/// 查询走 Manager 批量(lambdaQuery in), 只读无懒建副作用,
/// 绕开 `YsepKeyConfigService.findByChannelMchNo` 的空壳回显混淆(本检查只认库中真实行)。
@Component
@RequiredArgsConstructor
public class YsepConfigChecker implements ChannelMerchantConfigChecker {

    private final YsepKeyConfigManager ysepKeyConfigManager;
    private final YsepCapabilityResolver capabilities;

    @Override
    public List<String> findByUpstream(String mchNo, String keyword) {
        return ysepKeyConfigManager.lambdaQuery()
                .select(YsepKeyConfig::getChannelMchNo)
                .eq(StrUtil.isNotBlank(mchNo), YsepKeyConfig::getMchNo, mchNo)
                .and(q -> q.like(YsepKeyConfig::getSponsorMchNo, keyword)
                        .or().like(YsepKeyConfig::getPayeeMchNo, keyword))
                .list().stream().map(YsepKeyConfig::getChannelMchNo).toList();
    }

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.YSEP_PAY.getCode(), ProductEnum.YSEQT_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        if (merchants.isEmpty()) {
            return Map.of();
        }
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号一次批量查询(通道商户号全局唯一, 一商户一行, 无沙箱)
        Map<String, YsepKeyConfig> keyMap = ysepKeyConfigManager
                .listByChannelMchNos(channelMchNos).stream()
                .collect(Collectors.toMap(YsepKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        var available = capabilities.resolve(merchants);
        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            YsepKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (key == null || !Objects.equals(key.getMchNo(), ref.getMchNo())
                    || (StrUtil.isNotBlank(key.getProduct()) && !Objects.equals(key.getProduct(), ref.getProduct()))) {
                // 缺行或归属不一致时不暴露上游编号，完整列出缺失项。
                key = new YsepKeyConfig();
            }
            // 发起方商户号
            if (StrUtil.isBlank(key.getSponsorMchNo())) {
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            }
            // 收款商户号
            if (StrUtil.isBlank(key.getPayeeMchNo())) {
                missing.add(ChannelConfigFieldEnum.SUB_MCH_NO);
            }
            // 业务代码(仅 ysep_pay 使用, yseqt_pay 不判)
            if (ProductEnum.YSEP_PAY.getCode().equals(ref.getProduct())
                    && StrUtil.isBlank(key.getBusinessCode())) {
                missing.add(ChannelConfigFieldEnum.BUSINESS_CODE);
            }
            // 商户私钥证书与密码(合并判定, 有证书无密码=缺证书)
            if (StrUtil.isBlank(key.getMerchantCertPfx()) || StrUtil.isBlank(key.getMerchantCertPassword())) {
                missing.add(ChannelConfigFieldEnum.MERCHANT_CERT);
            }
            // 银盛平台公钥证书
            if (StrUtil.isBlank(key.getYsepayPublicCert())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_CERT);
            }
            resultMap.put(ref.getId(), buildResult(missing).setUpstreamMchNo(key.getPayeeMchNo())
                    .setUsableCapabilities(available.get(ref.getId())));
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
