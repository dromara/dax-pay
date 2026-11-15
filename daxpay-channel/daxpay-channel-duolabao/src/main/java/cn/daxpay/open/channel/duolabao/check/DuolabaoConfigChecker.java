package cn.daxpay.open.channel.duolabao.check;

import cn.daxpay.open.channel.duolabao.dao.direct.DuolabaoDirectKeyConfigManager;
import cn.daxpay.open.channel.duolabao.entity.direct.DuolabaoDirectKeyConfig;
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

/// # 哆啦宝通道商户配置完整性检查器(duolabao_pay)
///
/// 检查项: `duolabao_direct_key_config`(按通道商户号+沙箱双环境并存)的
/// 商户编号(customerNum) / 公钥(accessKey) / 私钥(secretKey);
/// 店铺编号(shopNum)/代理商编号(agentNum)可空不参与判定。
/// 查询走 Manager 批量(lambdaQuery in + sandbox), **绕开**
/// [cn.daxpay.open.channel.duolabao.service.direct.DuolabaoDirectKeyConfigService#findByChannelMchNo]
/// 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class DuolabaoConfigChecker implements ChannelMerchantConfigChecker {

    private final DuolabaoDirectKeyConfigManager duolabaoDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.DUOLABAO_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 双环境并存: 按商户沙箱标志分组, 各自一次批量查询(通道商户号+沙箱定位唯一行)
        Map<String, DuolabaoDirectKeyConfig> keyMap = new HashMap<>();
        merchants.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> duolabaoDirectKeyConfigManager
                        .listByChannelMchNos(refs.stream().map(ChannelMerchantRef::getChannelMchNo).toList(), sandbox)
                        .forEach(key -> keyMap.put(key.getChannelMchNo(), key)));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            DuolabaoDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            // 商户编号(开放平台主体标识)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getCustomerNum())) {
                missing.add(ChannelConfigFieldEnum.PARTNER_ID);
            }
            // 公钥(accessKey, Header 身份标识)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getAccessKey())) {
                missing.add(ChannelConfigFieldEnum.ACCESS_KEY);
            }
            // 私钥(secretKey, token 签名与回调验签)
            if (Objects.isNull(key) || StrUtil.isBlank(key.getSecretKey())) {
                missing.add(ChannelConfigFieldEnum.APP_SECRET);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }
}
