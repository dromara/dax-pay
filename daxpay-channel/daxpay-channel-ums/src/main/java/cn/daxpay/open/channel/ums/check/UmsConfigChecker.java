package cn.daxpay.open.channel.ums.check;

import cn.daxpay.open.channel.ums.dao.direct.UmsDirectKeyConfigManager;
import cn.daxpay.open.channel.ums.entity.direct.UmsDirectKeyConfig;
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

/// # 银联商务直连通道商户配置完整性检查器(ums_qrcode/ums_jsapi/ums_app/ums_mini/ums_h5/ums_barcode)
///
/// 六产品共用 `ums_direct_key_config`(按通道商户号+沙箱, 双环境并存), 被扫产品不使用异步回调通讯密钥，其余产品判定同一套:
/// 银联商务商户号(merchantNo) / 终端号(terminalNo) / 应用 AppId(umsAppId) /
/// 应用密钥(appKey) / 通讯密钥(secretKey) 五件套。
///
/// 查询走 Manager 批量(lambdaQuery in + sandbox 条件), 只读无懒建副作用,
/// 绕开 `UmsDirectKeyConfigService.findByChannelMchNo` 的懒建(写库落空行)副作用。
@Component
@RequiredArgsConstructor
public class UmsConfigChecker implements ChannelMerchantConfigChecker {

    private final UmsDirectKeyConfigManager umsDirectKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(ProductEnum.UMS_QRCODE.getCode(), ProductEnum.UMS_JSAPI.getCode(),
                ProductEnum.UMS_APP.getCode(), ProductEnum.UMS_MINI.getCode(),
                ProductEnum.UMS_H5.getCode(), ProductEnum.UMS_BARCODE.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        List<String> channelMchNos = merchants.stream().map(ChannelMerchantRef::getChannelMchNo).toList();
        // 密钥配置按通道商户号+沙箱一次批量查询(双环境并存, 六产品共用一表)
        Map<String, UmsDirectKeyConfig> keyMap = umsDirectKeyConfigManager
                .listByChannelMchNosAndSandbox(channelMchNos, merchants.getFirst().isSandbox()).stream()
                .collect(Collectors.toMap(UmsDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            UmsDirectKeyConfig key = keyMap.get(ref.getChannelMchNo());
            if (Objects.isNull(key)) {
                // 密钥配置行缺失: 按首字段报
                missing.add(ChannelConfigFieldEnum.MCH_NO);
            } else {
                // 银联商务商户号
                if (StrUtil.isBlank(key.getMerchantNo())) {
                    missing.add(ChannelConfigFieldEnum.MCH_NO);
                }
                // 终端号
                if (StrUtil.isBlank(key.getTerminalNo())) {
                    missing.add(ChannelConfigFieldEnum.TERM_NO);
                }
                // 银联商务应用 AppId
                if (StrUtil.isBlank(key.getUmsAppId())) {
                    missing.add(ChannelConfigFieldEnum.APP_ID);
                }
                // 应用密钥(HmacSHA256 签名用)
                if (StrUtil.isBlank(key.getAppKey())) {
                    missing.add(ChannelConfigFieldEnum.API_KEY);
                }
                // 通讯密钥(回调验签用)
                if (!ProductEnum.UMS_BARCODE.getCode().equals(ref.getProduct()) && StrUtil.isBlank(key.getSecretKey())) {
                    missing.add(ChannelConfigFieldEnum.APP_SECRET);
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
