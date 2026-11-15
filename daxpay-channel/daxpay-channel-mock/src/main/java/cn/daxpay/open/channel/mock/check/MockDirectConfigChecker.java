package cn.daxpay.open.channel.mock.check;

import cn.daxpay.open.channel.mock.dao.credential.MockDirectCredentialManager;
import cn.daxpay.open.channel.mock.entity.credential.MockPayCredential;
import cn.daxpay.open.payment.common.check.channel.ChannelConfigFieldEnum;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigChecker;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # Mock 模拟通道直连商户配置完整性检查器(mock_pay)
///
/// 检查项: `mock_pay_credential`(按通道商户号一行)的商户私钥 + 平台公钥两件套
/// (口径同 [cn.daxpay.open.channel.mock.service.credential.MockDirectCredentialService#findUsable],
/// 两段 PEM 均非空才算已配置; 网关地址可空不参与判定)。
/// 缺失不逐项拆分, 统一报 KEY_CONFIG_MISSING。
/// 查询走 Manager 批量(lambdaQuery in), 只读无懒建副作用。随 MockChannelApp 仅 DEV 装配,
/// PROD 下本检查器不注册, mock_pay 产品按「未实现检查器」处理。
@Component
@RequiredArgsConstructor
public class MockDirectConfigChecker implements ChannelMerchantConfigChecker {

    private final MockDirectCredentialManager mockDirectCredentialManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.MOCK_PAY.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 商户级密钥一次批量查询(一通道商户一行)
        Map<String, MockPayCredential> credentialMap = mockDirectCredentialManager
                .listByChannelMchNos(merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(MockPayCredential::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            MockPayCredential credential = credentialMap.get(ref.getChannelMchNo());
            // 两件套齐 = 已配置(与装配链 findUsable 口径一致)
            boolean configured = credential != null
                    && StrUtil.isNotBlank(credential.getMerchantPrivateKey())
                    && StrUtil.isNotBlank(credential.getPlatformPublicKey());
            resultMap.put(ref.getId(), configured
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(List.of(ChannelConfigFieldEnum.KEY_CONFIG_MISSING)));
        }
        return resultMap;
    }
}
