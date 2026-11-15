package cn.daxpay.open.channel.yizhifubj.check;

import cn.daxpay.open.channel.yizhifubj.dao.direct.YizhifubjDirectKeyConfigManager;
import cn.daxpay.open.channel.yizhifubj.entity.direct.YizhifubjDirectKeyConfig;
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

/// # 一直付(首信易)直连通道商户配置完整性检查器(yizhifubj_pay)
///
/// 检查项: `yizhifubj_direct_key_config`(按通道商户号+沙箱, 双环境并存)的
/// 一直付商户编号(merchantId) / 商户 pfx 证书(certPfx 与 certPassword 合并判定,
/// 有证书无密码同报 MERCHANT_CERT); partnerId/reportSerialNo/platformCert 为可选项
/// (平台证书空时子应用回退内置默认证书), 不参与判定。
///
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `YizhifubjDirectKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class YizhifubjConfigChecker implements ChannelMerchantConfigChecker {

    private final YizhifubjDirectKeyConfigManager yizhifubjDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.YIZHIFU_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存)
        Map<String, YizhifubjDirectKeyConfig> keyMap = yizhifubjDirectKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(YizhifubjDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            YizhifubjDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            } else {
                // 一直付商户编号
                if (StrUtil.isBlank(key.getMerchantId())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 商户 pfx 证书与密码(合并判定, 有证书无密码=缺证书)
                if (StrUtil.isBlank(key.getCertPfx()) || StrUtil.isBlank(key.getCertPassword())) {
                    missing.add(ChannelConfigFieldEnum.MERCHANT_CERT);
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
