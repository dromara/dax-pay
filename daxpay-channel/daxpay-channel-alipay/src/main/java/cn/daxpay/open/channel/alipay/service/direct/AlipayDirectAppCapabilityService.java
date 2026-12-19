package cn.daxpay.open.channel.alipay.service.direct;

import cn.daxpay.open.channel.alipay.code.AlipayDirectAppTypeCode;
import cn.daxpay.open.channel.alipay.code.AlipayQrProductCode;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectChannelMerchantManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectChannelMerchant;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.channel.alipay.convert.direct.AlipayDirectAppCapabilityConvert;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppCapabilityManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAppCapability;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAppCapabilityBatchParam;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAppCapabilityItem;
import cn.daxpay.open.channel.alipay.result.direct.AlipayDirectAppCapabilityResult;
import cn.daxpay.open.channel.alipay.result.direct.AlipayDirectCapabilityOption;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.product.AbsProductStrategy;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Objects;

/// # 支付宝直连商户应用支付能力关联
///
/// 管理通道商户维度下「支付能力 → 应用」的绑定关系。
/// 支付时通过 [#resolveApp] 解析当前能力对应的应用：仅显式绑定。
///
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayDirectAppCapabilityService {

    private final AlipayDirectChannelMerchantManager merchantManager;
    private final AlipayDirectAppCapabilityManager capabilityManager;
    private final AlipayDirectAppManager alipayDirectAppManager;

    /// 查询通道商户下的能力关联列表，并填充应用展示信息(应用名称/ID/类型)
    public List<AlipayDirectAppCapabilityResult> listByChannelMchNo(String mchNo, String channelMchNo) {
        List<AlipayDirectAppCapability> rels = capabilityManager.listByChannelMchNo(channelMchNo);
        if (rels.isEmpty()) {
            return List.of();
        }
        // 批量查询该通道商户下全部应用，构建 id → app 映射用于填充展示字段
        Map<Long, AlipayDirectApp> appMap = alipayDirectAppManager.listByMchNoAndChannelMchNo(mchNo, channelMchNo)
                .stream()
                .collect(Collectors.toMap(AlipayDirectApp::getId, Function.identity()));
        return rels.stream()
                .map(rel -> fillResult(rel, appMap.get(rel.getAlipayDirectAppId())))
                .toList();
    }

    private AlipayDirectChannelMerchant requireMerchant(String mchNo, String channelMchNo) {
        return merchantManager.lambdaQuery()
                .eq(AlipayDirectChannelMerchant::getMchNo, mchNo)
                .eq(AlipayDirectChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt()
                // 支付宝直连通道商户不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
    }

    public String qrProductCode(String mchNo, String channelMchNo) {
        return StrUtil.nullToEmpty(requireMerchant(mchNo, channelMchNo).getQrProductCode());
    }

    /// 全量保存能力关联(先清后插)，校验应用归属与能力唯一
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(AlipayDirectAppCapabilityBatchParam param) {
        String mchNo = param.getMchNo();
        String channelMchNo = param.getChannelMchNo();
        List<AlipayDirectAppCapabilityItem> items = param.getItems();
        // 清空绑定时也须校验归属，扫码产品和绑定在同一事务内保存
        var merchant = requireMerchant(mchNo, channelMchNo);
        String code = param.getQrProductCode();
        if (code != null) {
            if (!AlipayQrProductCode.isValid(code)) {
                // 不支持的扫码产品
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.channel.alipay.invalidQrProductCode");
            }
            merchantManager.lambdaUpdate()
                    .eq(AlipayDirectChannelMerchant::getId, merchant.getId())
                    .set(AlipayDirectChannelMerchant::getQrProductCode, AlipayQrProductCode.normalize(code))
                    .update();
        }
        // 先清空旧关联
        capabilityManager.deleteByChannelMchNo(channelMchNo);
        if (CollUtil.isEmpty(items)) {
            return;
        }
        // 查询该通道商户下全部应用，校验应用归属
        List<AlipayDirectApp> apps = alipayDirectAppManager.listByMchNoAndChannelMchNo(mchNo, channelMchNo);
        Map<Long, AlipayDirectApp> appMap = apps.stream()
                .collect(Collectors.toMap(AlipayDirectApp::getId, Function.identity()));
        HashSet<String> capabilitySet = new HashSet<>();
        for (AlipayDirectAppCapabilityItem item : items) {
            // 能力不可重复
            if (!capabilitySet.add(item.getCapability())) {
                // 支付能力[{0}]重复配置
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.channel.alipay.capabilityDuplicate", item.getCapability());
            }
            // 应用归属校验
            AlipayDirectApp app = appMap.get(item.getAlipayDirectAppId());
            if (Objects.isNull(app)) {
                // 支付宝: 直连商户应用不存在
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.channel.alipay.mchAppNotFound");
            }
            // 应用类型与支付能力强校验
            if (!AlipayDirectAppTypeCode.isCompatible(app.getAppType(), item.getCapability())) {
                // 支付宝: 应用类型与支付能力不匹配
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.channel.alipay.appTypeCapabilityMismatch");
            }
            var entity = new AlipayDirectAppCapability()
                    .setChannelMchNo(channelMchNo)
                    .setCapability(item.getCapability())
                    .setAlipayDirectAppId(item.getAlipayDirectAppId());
            entity.setMchNo(mchNo);
            capabilityManager.save(entity);
        }
    }

    /// 检查应用引用，不在改类型或删除应用时自动解绑
    public boolean isBound(Long appId) {
        return capabilityManager.lambdaQuery()
                .eq(AlipayDirectAppCapability::getAlipayDirectAppId, appId)
                .exists();
    }

    /// 支付与回调仅接受显式绑定；应用类型只用于配置时推荐
    public Optional<AlipayDirectApp> resolveApp(String channelMchNo, String capability) {
        if (StrUtil.hasBlank(channelMchNo, capability)) {
            return Optional.empty();
        }
        return capabilityManager.findOne(channelMchNo, capability)
                .flatMap(rel -> alipayDirectAppManager.findById(rel.getAlipayDirectAppId()));
    }

    /// 查询支付宝直连产品支持的支付能力候选列表(含国际化名称)
    public List<AlipayDirectCapabilityOption> listSupportedCapabilities() {
        AbsProductStrategy strategy = PaymentStrategyFactory.createByProduct(
                ProductEnum.ALIPAY.getCode(), AbsProductStrategy.class);
        return strategy.methodCapabilityMapping().values().stream()
                .flatMap(List::stream)
                .distinct()
                .map(cap -> new AlipayDirectCapabilityOption(cap.getCode(), I18nUtil.getEnumName(cap)))
                .toList();
    }

    /// 填充关联结果的应用展示字段
    private AlipayDirectAppCapabilityResult fillResult(AlipayDirectAppCapability rel, AlipayDirectApp app) {
        AlipayDirectAppCapabilityResult result = AlipayDirectAppCapabilityConvert.CONVERT.toResult(rel);
        if (Objects.nonNull(app)) {
            result.setAppName(app.getAppName())
                    .setAliAppId(app.getAliAppId())
                    .setAppType(app.getAppType());
        }
        return result;
    }
}
