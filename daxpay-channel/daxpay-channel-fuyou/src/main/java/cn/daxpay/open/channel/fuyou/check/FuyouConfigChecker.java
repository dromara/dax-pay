package cn.daxpay.open.channel.fuyou.check;

import cn.daxpay.open.channel.fuyou.dao.direct.FuyouDirectKeyConfigManager;
import cn.daxpay.open.channel.fuyou.dao.isv.FuyouIsvChannelMerchantManager;
import cn.daxpay.open.channel.fuyou.dao.isv.FuyouIsvKeyConfigManager;
import cn.daxpay.open.channel.fuyou.dao.rsa.FuyouRsaKeyConfigManager;
import cn.daxpay.open.channel.fuyou.entity.direct.FuyouDirectKeyConfig;
import cn.daxpay.open.channel.fuyou.entity.isv.FuyouIsvChannelMerchant;
import cn.daxpay.open.channel.fuyou.entity.isv.FuyouIsvKeyConfig;
import cn.daxpay.open.channel.fuyou.entity.rsa.FuyouRsaKeyConfig;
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

/// # 富友通道商户配置完整性检查器(fuyou 五产品)
///
/// 按产品分派到不同的配置形态(通道 fuyou_pay 承载全部五个产品):
/// 1. 服务商(pay/partner): 绑定 `fuyou_isv_channel_merchant` 的富友商户号(fuyouMchNo)/终端号(termNo)
///    + 产品级 `fuyou_isv_key_config`(按 product+沙箱双环境并存)的应用编号(fyAppId)/私钥/公钥/订单前缀(orderPrefix)
/// 2. 商户前置(direct): `fuyou_direct_key_config`(按通道商户号一行)的商户号(mchntCd)/商户密钥(mchntKey)/终端号(termNo)
/// 3. 互联网直连与 H5 聚合收银台(internet/h5): 共用 `fuyou_rsa_key_config`(按通道商户号一行)的
///    商户号(mchntCd)/商户私钥(privateKey)/富友平台公钥(publicKey)
///
/// 产品级密钥缺失时该产品下所有商户报同样缺失——预期行为, 与产品级 ProductBindingChecker 互补。
/// 查询全部走 Manager 批量, **绕开** 富友各 KeyConfigService 的懒建/写库副作用
/// (isv 产品级见 [cn.daxpay.open.channel.fuyou.service.isv.FuyouIsvKeyConfigService#findByProduct];
/// direct/rsa 的 service.find 为只读, 此处为满足批量契约避免 N+1 统一走 Manager)。
@Component
@RequiredArgsConstructor
public class FuyouConfigChecker implements ChannelMerchantConfigChecker {

    /// 服务商形态产品(pay/partner): 绑定 + 产品级密钥
    private static final Set<String> ISV_PRODUCTS = Set.of(
            ProductEnum.FUYOU_PAY.getCode(),
            ProductEnum.FUYOU_PARTNER.getCode());

    /// RSA 信封形态产品(internet/h5): 互联网直连与 H5 聚合收银台共用 fuyou_rsa_key_config
    private static final Set<String> RSA_PRODUCTS = Set.of(
            ProductEnum.FUYOU_INTERNET.getCode(),
            ProductEnum.FUYOU_H5.getCode());

    private final FuyouIsvChannelMerchantManager fuyouIsvChannelMerchantManager;

    private final FuyouIsvKeyConfigManager fuyouIsvKeyConfigManager;

    private final FuyouDirectKeyConfigManager fuyouDirectKeyConfigManager;

    private final FuyouRsaKeyConfigManager fuyouRsaKeyConfigManager;

    @Override
    public Set<String> getProducts() {
        return Set.of(
                ProductEnum.FUYOU_PAY.getCode(),
                ProductEnum.FUYOU_PARTNER.getCode(),
                ProductEnum.FUYOU_DIRECT.getCode(),
                ProductEnum.FUYOU_INTERNET.getCode(),
                ProductEnum.FUYOU_H5.getCode());
    }

    @Override
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants) {
        // 按产品形态分桶: 服务商(pay/partner) / 商户前置(direct) / 互联网直连与 H5(internet/h5)
        List<ChannelMerchantRef> isvRefs = merchants.stream()
                .filter(ref -> ISV_PRODUCTS.contains(ref.getProduct()))
                .toList();
        List<ChannelMerchantRef> directRefs = merchants.stream()
                .filter(ref -> ProductEnum.FUYOU_DIRECT.getCode().equals(ref.getProduct()))
                .toList();
        List<ChannelMerchantRef> rsaRefs = merchants.stream()
                .filter(ref -> RSA_PRODUCTS.contains(ref.getProduct()))
                .toList();

        // 服务商绑定一次批量查询(channelMchNo 全局唯一, 一通道商户一行)
        Map<String, FuyouIsvChannelMerchant> bindingMap = isvRefs.isEmpty() ? Map.of()
                : fuyouIsvChannelMerchantManager
                .listByChannelMchNos(isvRefs.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(FuyouIsvChannelMerchant::getChannelMchNo, Function.identity(), (a, b) -> a));
        // 服务商产品级密钥(双环境并存): 按商户沙箱标志分组, 各自一次批量查询, 按产品定位
        Map<String, FuyouIsvKeyConfig> isvKeyByProduct = new HashMap<>();
        isvRefs.stream()
                .collect(Collectors.partitioningBy(ChannelMerchantRef::isSandbox))
                .forEach((sandbox, refs) -> fuyouIsvKeyConfigManager
                        .listByProducts(refs.stream().map(ChannelMerchantRef::getProduct).distinct().toList(), sandbox)
                        .forEach(key -> isvKeyByProduct.put(key.getProduct(), key)));
        // 商户前置与 RSA 信封密钥各一次批量查询(channelMchNo 全局唯一)
        Map<String, FuyouDirectKeyConfig> directKeyMap = directRefs.isEmpty() ? Map.of()
                : fuyouDirectKeyConfigManager
                .listByChannelMchNos(directRefs.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(FuyouDirectKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));
        Map<String, FuyouRsaKeyConfig> rsaKeyMap = rsaRefs.isEmpty() ? Map.of()
                : fuyouRsaKeyConfigManager
                .listByChannelMchNos(rsaRefs.stream().map(ChannelMerchantRef::getChannelMchNo).toList()).stream()
                .collect(Collectors.toMap(FuyouRsaKeyConfig::getChannelMchNo, Function.identity(), (a, b) -> a));

        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        for (ChannelMerchantRef ref : merchants) {
            List<ChannelConfigFieldEnum> missing = new ArrayList<>();
            if (ISV_PRODUCTS.contains(ref.getProduct())) {
                checkIsv(ref, bindingMap, isvKeyByProduct, missing);
            } else if (isDirectProduct(ref)) {
                checkDirect(ref, directKeyMap, missing);
            } else {
                checkRsa(ref, rsaKeyMap, missing);
            }
            resultMap.put(ref.getId(), missing.isEmpty()
                    ? ChannelMerchantConfigCheckResult.configured()
                    : ChannelMerchantConfigCheckResult.unconfigured(missing));
        }
        return resultMap;
    }

    /// 是否商户前置(direct)形态
    private boolean isDirectProduct(ChannelMerchantRef ref) {
        return ProductEnum.FUYOU_DIRECT.getCode().equals(ref.getProduct());
    }

    /// 服务商形态(pay/partner): 绑定行 + 产品级密钥逐字段判定
    private void checkIsv(ChannelMerchantRef ref,
                          Map<String, FuyouIsvChannelMerchant> bindingMap,
                          Map<String, FuyouIsvKeyConfig> isvKeyByProduct,
                          List<ChannelConfigFieldEnum> missing) {
        FuyouIsvChannelMerchant binding = bindingMap.get(ref.getChannelMchNo());
        // 富友商户号(mchnt_cd)
        if (Objects.isNull(binding) || StrUtil.isBlank(binding.getFuyouMchNo())) {
            missing.add(ChannelConfigFieldEnum.MCH_NO);
        }
        // 终端号(term_id)
        if (Objects.isNull(binding) || StrUtil.isBlank(binding.getTermNo())) {
            missing.add(ChannelConfigFieldEnum.TERM_NO);
        }
        // 产品级服务商密钥(缺失时该产品下所有商户同样报缺)
        FuyouIsvKeyConfig key = isvKeyByProduct.get(ref.getProduct());
        // 富友应用编号(机构号 ins_cd)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getFyAppId())) {
            missing.add(ChannelConfigFieldEnum.APP_ID);
        }
        // 商户私钥
        if (Objects.isNull(key) || StrUtil.isBlank(key.getPrivateKey())) {
            missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
        }
        // 富友公钥(验签)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getPublicKey())) {
            missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
        }
        // 订单前缀(回调凭 mchnt_order_no 反查平台订单)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getOrderPrefix())) {
            missing.add(ChannelConfigFieldEnum.ORDER_PREFIX);
        }
    }

    /// 商户前置形态(direct): 单行密钥逐字段判定
    private void checkDirect(ChannelMerchantRef ref,
                             Map<String, FuyouDirectKeyConfig> directKeyMap,
                             List<ChannelConfigFieldEnum> missing) {
        FuyouDirectKeyConfig key = directKeyMap.get(ref.getChannelMchNo());
        // 富友商户号(mchnt_cd)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getMchntCd())) {
            missing.add(ChannelConfigFieldEnum.MCH_NO);
        }
        // 商户密钥(mchnt_key, MD5 签名)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getMchntKey())) {
            missing.add(ChannelConfigFieldEnum.API_KEY);
        }
        // 终端号(term_id)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getTermNo())) {
            missing.add(ChannelConfigFieldEnum.TERM_NO);
        }
    }

    /// RSA 信封形态(internet/h5): 单行密钥逐字段判定
    private void checkRsa(ChannelMerchantRef ref,
                          Map<String, FuyouRsaKeyConfig> rsaKeyMap,
                          List<ChannelConfigFieldEnum> missing) {
        FuyouRsaKeyConfig key = rsaKeyMap.get(ref.getChannelMchNo());
        // 富友商户号(mchnt_cd)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getMchntCd())) {
            missing.add(ChannelConfigFieldEnum.MCH_NO);
        }
        // 商户私钥(响应/回调解密)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getPrivateKey())) {
            missing.add(ChannelConfigFieldEnum.PRIVATE_KEY);
        }
        // 富友平台公钥(请求加密)
        if (Objects.isNull(key) || StrUtil.isBlank(key.getPublicKey())) {
            missing.add(ChannelConfigFieldEnum.PUBLIC_KEY);
        }
    }
}
