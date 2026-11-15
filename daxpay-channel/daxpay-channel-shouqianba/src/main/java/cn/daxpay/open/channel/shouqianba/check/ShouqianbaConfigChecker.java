package cn.daxpay.open.channel.shouqianba.check;

import cn.daxpay.open.channel.shouqianba.dao.direct.ShouqianbaDirectKeyConfigManager;
import cn.daxpay.open.channel.shouqianba.entity.direct.ShouqianbaDirectKeyConfig;
import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigChecker;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 收钱吧直连通道商户配置完整性检查器(shouqianba)
///
/// 检查项: `shouqianba_direct_key_config`(按通道商户号+沙箱, 双环境并存)的
/// 终端号(terminalSn)与终端密钥(terminalKey)两件套。
///
/// **注意: 本模块缺 `META-INF/spring/...AutoConfiguration.imports` 未装配, 本类未加 `@Component`**;
/// 上线时补 imports 并加 @Component(补 imports 会激活整模块 bean, 须用户拍板, 本批不动)。
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `ShouqianbaDirectKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@RequiredArgsConstructor
public class ShouqianbaConfigChecker implements ChannelMerchantConfigChecker {

    private final ShouqianbaDirectKeyConfigManager shouqianbaDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.SHOUQIANBA.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存)
        Map<String, ShouqianbaDirectKeyConfig> keyMap = shouqianbaDirectKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(ShouqianbaDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            ShouqianbaDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.TERMINAL_SN);
            } else {
                // 收钱吧终端号
                if (StrUtil.isBlank(key.getTerminalSn())) {
                    missing.add(ChannelConfigFieldEnum.TERMINAL_SN);
                }
                // 收钱吧终端密钥
                if (StrUtil.isBlank(key.getTerminalKey())) {
                    missing.add(ChannelConfigFieldEnum.TERMINAL_KEY);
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
