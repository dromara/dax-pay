package cn.daxpay.open.payment.merchant.service.config;

import cn.daxpay.open.payment.masterdata.dao.product.PayProductManager;
import cn.daxpay.open.payment.masterdata.entity.product.PayProduct;
import cn.daxpay.open.payment.merchant.dao.config.MchProductConfigManager;
import cn.daxpay.open.payment.merchant.entity.config.MchProductConfig;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/// # 商户支付产品授权校验(平台 → 商户)
///
/// 运行时唯一生效口径, 供通道商户创建([cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager#save])调用。
/// 下单运行态另经 [#isRuntimeAllowed]/[#assertRuntimeAllowed] 做保守封禁校验(仅显式封禁拒绝, 配置缺失放行)。
///
/// 语义(两层):
/// - 平台产品总闸 `pay_md_product.enabled` 停用时, 任何商户都不可用;
/// - 商户显式配置(`mch_product_config`) 优先: enable=true 平台开通 / enable=false 平台封禁;
/// - 无显式配置时默认放行(存量商户不受影响, 仅显式封禁才拦截)。
@Service
@RequiredArgsConstructor
public class MchProductAuthService {

    private final MchProductConfigManager mchProductConfigManager;

    private final PayProductManager payProductManager;

    /// 商户是否可用该支付产品(产品编码空时按通道级判断: 通道下任一产品可用即可)
    public boolean isProductEnabled(String mchNo, String channel, String product) {
        if (StrUtil.isBlank(mchNo)) {
            // 无商户号(平台级预检)按放行处理, 实际写入路径上商户号必填
            return true;
        }
        if (StrUtil.isBlank(product)) {
            return this.isChannelEnabled(mchNo, channel);
        }
        if (!this.isPlatformProductEnabled(product)) {
            return false;
        }
        Boolean explicit = mchProductConfigManager
                .findByMchNoAndChannelAndProduct(mchNo, channel, product)
                .map(MchProductConfig::isEnable)
                .orElse(null);
        return this.effective(true, explicit);
    }

    /// 通道下是否有任一产品对该商户可用(通道级判断: 通道下拉等场景使用)
    ///
    /// 批量口径: 商户通道内显式配置单查一次, 不逐产品回库。
    public boolean isChannelEnabled(String mchNo, String channel) {
        if (StrUtil.isBlank(mchNo)) {
            return true;
        }
        Map<String, Boolean> explicitMap = mchProductConfigManager.findAllByMchNoAndChannel(mchNo, channel).stream()
                .collect(Collectors.toMap(MchProductConfig::getProduct, MchProductConfig::isEnable, (a, b) -> a));
        for (ProductEnum product : ProductEnum.values()) {
            if (!StrUtil.equals(product.getChannel(), channel)) {
                continue;
            }
            if (!this.isPlatformProductEnabled(product.getCode())) {
                continue;
            }
            if (this.effective(true, explicitMap.get(product.getCode()))) {
                return true;
            }
        }
        return false;
    }

    /// 校验商户支付产品授权, 未授权抛 [PayErrorCode#MCH_PRODUCT_NOT_AUTHORIZED]; 平台产品停用单独提示
    public void assertProductEnabled(String mchNo, String channel, String product) {
        if (StrUtil.isBlank(product)) {
            if (!this.isChannelEnabled(mchNo, channel)) {
                // 授权: 商户未获通道授权
                throw new BizInfoException(PayErrorCode.MCH_PRODUCT_NOT_AUTHORIZED,
                        "error.payment.merchant.channelNotAuthorized", channel);
            }
            return;
        }
        if (!this.isPlatformProductEnabled(product)) {
            // 授权: 平台产品已停用
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.payment.merchant.productDisabled", this.productDisplayName(product));
        }
        if (!this.isProductEnabled(mchNo, channel, product)) {
            // 授权: 商户未获支付产品授权
            throw new BizInfoException(PayErrorCode.MCH_PRODUCT_NOT_AUTHORIZED,
                    "error.payment.merchant.productNotAuthorized", this.productDisplayName(product));
        }
    }

    /// 生效口径(纯函数): 平台总闸 && (显式配置优先, 无显式配置默认放行)
    /// @param platformEnabled 平台产品是否启用
    /// @param explicitEnable 商户显式配置值(null=无显式配置, 默认放行)
    public boolean effective(boolean platformEnabled, Boolean explicitEnable) {
        return platformEnabled && (explicitEnable != null ? explicitEnable : true);
    }

    /// 运行时下单产品是否允许(保守口径: 仅显式封禁拒绝, 配置缺失视为允许)
    ///
    /// 与进件口径 [#isProductEnabled] 的差异: 仅在「平台产品总闸停用」或「商户显式封禁」时拒绝,
    /// 避免存量商户在未维护授权明细时被支付链路误杀; 产品编码未解析时按放行处理, 交由路由/策略层报错。
    ///
    /// @return true=允许下单, false=显式封禁
    public boolean isRuntimeAllowed(String mchNo, String channel, String product) {
        if (StrUtil.isBlank(mchNo) || StrUtil.isBlank(product)) {
            return true;
        }
        if (!this.isPlatformProductEnabled(product)) {
            return false;
        }
        Boolean explicit = mchProductConfigManager
                .findByMchNoAndChannelAndProduct(mchNo, channel, product)
                .map(MchProductConfig::isEnable)
                .orElse(null);
        return this.effective(true, explicit);
    }

    /// 运行时校验下单产品未被显式封禁, 对应错误码 20107; 配置缺失放行
    public void assertRuntimeAllowed(String mchNo, String channel, String product) {
        if (this.isRuntimeAllowed(mchNo, channel, product)) {
            return;
        }
        // 运行时: 商户支付产品已被停用
        throw new BizInfoException(PayErrorCode.MCH_PRODUCT_NOT_AUTHORIZED,
                "error.payment.merchant.productRuntimeBlocked", this.productDisplayName(product));
    }

    /// 平台产品总闸(产品在 `pay_md_product` 无行时按启用处理, 与产品主数据口径一致)
    public boolean isPlatformProductEnabled(String product) {
        return payProductManager.findByCode(product)
                .map(PayProduct::isEnabled)
                .orElse(true);
    }

    /// 批量加载平台产品启停(运营端商户产品授权页一次性取用, 单次查询)
    public Map<String, Boolean> loadPlatformProductEnabled() {
        Map<String, Boolean> dbMap = payProductManager.lambdaQuery().list().stream()
                .collect(Collectors.toMap(PayProduct::getCode, PayProduct::isEnabled, (a, b) -> a));
        return Arrays.stream(ProductEnum.values())
                .collect(Collectors.toMap(ProductEnum::getCode,
                        p -> dbMap.getOrDefault(p.getCode(), true), (a, b) -> a));
    }

    /// 产品展示名(按请求语言本地化, 未知名回退编码本身)
    private String productDisplayName(String product) {
        ProductEnum productEnum = ProductEnum.findByCodeOrNull(product);
        return productEnum != null ? I18nUtil.getEnumName(productEnum) : product;
    }
}
