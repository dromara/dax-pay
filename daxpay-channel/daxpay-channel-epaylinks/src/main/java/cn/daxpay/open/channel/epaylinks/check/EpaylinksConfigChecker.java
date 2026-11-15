package cn.daxpay.open.channel.epaylinks.check;

import cn.daxpay.open.channel.epaylinks.dao.direct.EpaylinksDirectKeyConfigManager;
import cn.daxpay.open.channel.epaylinks.entity.direct.EpaylinksDirectKeyConfig;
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

/// # 易票联通道商户配置完整性检查器(epay_links)
///
/// 检查项: `epaylinks_direct_key_config`(按通道商户号+沙箱双环境并存)的
/// 易票联商户编号(customerCode) / 签名编号(signNo) / 商户私钥(merchantPrivateKey) /
/// 平台公钥证书(platformCert); 上游商户号(channelMchtNo)可空不参与判定。
/// 查询走 Manager 批量(lambdaQuery in + sandbox), **绕开**
/// [cn.daxpay.open.channel.epaylinks.service.direct.EpaylinksDirectKeyConfigService#findByChannelMchNo]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class EpaylinksConfigChecker implements ChannelMerchantConfigChecker {

    private final EpaylinksDirectKeyConfigManager epaylinksDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.EPAY_LINKS.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 双环境并存: 按商户沙箱标志分组, 各自一次批量查询(通道商户号+沙箱定位唯一行)
        Map<String, EpaylinksDirectKeyConfig> keyMap = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> epaylinksDirectKeyConfigManager
                        .listByChannelMchNos(refs.stream().map(ChannelMerchantRef::getChannelMchNo).toList(), sandbox)
                        .forEach(key -> keyMap.put(key.getChannelMchNo(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            EpaylinksDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 易票联商户编号
            if (Objects.isNull(key) || StrUtil.isBlank(key.getCustomerCode())) {
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            }
            // 证书序列号(sign_no, 与商户私钥证书配套)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getSignNo())) {
                missing.add(ChannelConfigFieldEnum.SIGN_NO);
            }
            // 商户私钥
            if (Objects.isNull(key) || StrUtil.isBlank(key.getMerchantPrivateKey())) {
                missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
            }
            // 易票联平台公钥证书
            if (Objects.isNull(key) || StrUtil.isBlank(key.getPlatformCert())) {
                missing.add(ChannelConfigFieldEnum.PLATFORM_CERT);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
