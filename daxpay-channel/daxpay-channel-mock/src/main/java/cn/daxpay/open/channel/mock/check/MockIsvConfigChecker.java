package cn.daxpay.open.channel.mock.check;

import cn.daxpay.open.channel.mock.dao.credential.MockChannelCredentialManager;
import cn.daxpay.open.channel.mock.entity.credential.MockGatewayCredential;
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
import java.util.Optional;
import java.util.Set;

/// # Mock 模拟通道服务商配置完整性检查器(mock_isv)
///
/// 检查项: 全局单行 `mock_gateway_credential`(id 固定 1)的商户私钥 + 平台公钥两件套。
/// 产品级共享语义同 wechat_isv: 全局密钥缺失时该产品下所有商户报同样缺失。
/// 查询走 [MockChannelCredentialManager#findSingleton] 只读, **绕开**
/// [cn.daxpay.open.channel.mock.service.credential.MockChannelCredentialService#getOrInit]
/// 的懒建(查询落空行)副作用。随 MockChannelApp 仅 DEV 装配。
@Component
@RequiredArgsConstructor
public class MockIsvConfigChecker implements ChannelMerchantConfigChecker {

    private final MockChannelCredentialManager mockChannelCredentialManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.MOCK_ISV.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 全局单行配置一次查询(无行返回 empty, 不懒建)
        Optional<MockGatewayCredential> credential = mockChannelCredentialManager.findSingleton();
        boolean configured = credential.isPresent()
                && StrUtil.isNotBlank(credential.get().getMerchantPrivateKey())
                && StrUtil.isNotBlank(credential.get().getPlatformPublicKey());

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            // 产品级共享: 所有商户同一结果
            resultMap.put(ref.getId(), configured
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(List.of(ChannelConfigFieldEnum.KEY_CONFIG_MISSING)));
        }
        return resultMap;
    }
}
