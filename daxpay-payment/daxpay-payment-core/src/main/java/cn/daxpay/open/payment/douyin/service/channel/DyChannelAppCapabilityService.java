package cn.daxpay.open.payment.douyin.service.channel;

import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.douyin.convert.channel.DyChannelAppCapabilityConvert;
import cn.daxpay.open.payment.douyin.dao.channel.DyChannelAppCapabilityManager;
import cn.daxpay.open.payment.douyin.dao.merchant.DyMchAppManager;
import cn.daxpay.open.payment.douyin.entity.channel.DyChannelAppCapability;
import cn.daxpay.open.payment.douyin.entity.merchant.DyMchApp;
import cn.daxpay.open.payment.douyin.enums.DyAppTypeEnum;
import cn.daxpay.open.payment.douyin.param.channel.DyChannelAppCapabilityParam;
import cn.daxpay.open.payment.douyin.result.channel.DyChannelAppCapabilityResult;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.collection.CollUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Objects;

/// # 通道商户抖音应用能力绑定
///
/// 按通道商户和支付能力管理商户应用绑定；先删后插全量覆盖。
///
@Slf4j
@Service
@RequiredArgsConstructor
public class DyChannelAppCapabilityService {

    private final DyChannelAppCapabilityManager capabilityManager;
    private final DyMchAppManager dyMchAppManager;
    private final ChannelMerchantManager channelMerchantManager;

    /// 按通道商户号查询能力绑定列表，并填充应用展示信息
    public List<DyChannelAppCapabilityResult> listByChannelMchNo(String channelMchNo) {
        List<DyChannelAppCapability> rels = capabilityManager.listByChannelMchNo(channelMchNo);
        if (rels.isEmpty()) {
            return List.of();
        }
        // 通道绑定同属一商户，用首行 mchNo 批量加载商户应用
        String mchNo = rels.getFirst().getMchNo();
        Map<Long, DyMchApp> mchAppMap = dyMchAppManager.listByMchNo(mchNo).stream()
                .collect(Collectors.toMap(DyMchApp::getId, Function.identity()));
        return rels.stream()
                .map(rel -> fillResult(rel, mchAppMap))
                .toList();
    }

    /// 按通道商户全量保存能力绑定（先清后插）
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(String mchNo, String channelMchNo, List<DyChannelAppCapabilityParam> items) {
        // mchNo 缺失直接归入"通道商户与商户号不匹配"，避免下方 equals 触发 NPE
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 抖音: 通道商户与商户号不匹配
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.payment.douyin.channelMerchantMismatch");
        }
        // 校验通道商户存在且 mchNo 匹配
        ChannelMerchant channelMerchant = channelMerchantManager.findByChannelMchNo(channelMchNo)
                // 抖音: 通道商户不存在或商户号不匹配
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.payment.douyin.channelMerchantMismatch"));
        if (!mchNo.equals(channelMerchant.getMchNo())) {
            // 抖音: 通道商户与商户号不匹配
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.payment.douyin.channelMerchantMismatch");
        }
        // 先删该通道商户下全部绑定
        capabilityManager.deleteByChannelMchNo(channelMchNo);
        if (CollUtil.isEmpty(items)) {
            return;
        }
        Map<Long, DyMchApp> mchAppMap = dyMchAppManager.listByMchNo(mchNo).stream()
                .collect(Collectors.toMap(DyMchApp::getId, Function.identity()));
        // 通道能力绑定仅允许商户档，同一能力只能绑定一个应用
        HashSet<String> uniq = new HashSet<>();
        for (DyChannelAppCapabilityParam item : items) {
            if (!uniq.add(item.getCapability())) {
                // 抖音: 商户应用能力重复
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.payment.douyin.appTypeCapabilityMismatch");
            }
            DyMchApp app = mchAppMap.get(item.getDyAppRefId());
            if (Objects.isNull(app) || !mchNo.equals(app.getMchNo())) {
                // 抖音: 商户应用不存在或不属于当前商户
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.payment.douyin.mchAppNotFound");
            }
            // 应用类型与能力强校验
            if (!DyAppTypeEnum.isCompatible(app.getAppType(), item.getCapability())) {
                // 抖音: 应用类型与支付能力不匹配
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.payment.douyin.appTypeCapabilityMismatch");
            }
            var entity = new DyChannelAppCapability()
                    .setChannelMchNo(channelMchNo)
                    .setCapability(item.getCapability())
                    .setDyAppRefId(item.getDyAppRefId());
            // 运营端写 MchBaseEntity 必须显式 setMchNo
            entity.setMchNo(mchNo);
            capabilityManager.save(entity);
        }
    }

    /// 删除通道商户下全部能力绑定
    public void deleteByChannelMchNo(String channelMchNo) {
        capabilityManager.deleteByChannelMchNo(channelMchNo);
    }

    /// 填充冗余展示字段
    private DyChannelAppCapabilityResult fillResult(DyChannelAppCapability rel,
                                                    Map<Long, DyMchApp> mchAppMap) {
        DyChannelAppCapabilityResult result = DyChannelAppCapabilityConvert.CONVERT.toResult(rel);
        DyMchApp app = mchAppMap.get(rel.getDyAppRefId());
        if (Objects.nonNull(app)) {
            result.setAppName(app.getAppName())
                    .setDouyinAppId(app.getDouyinAppId())
                    .setAppType(app.getAppType());
        }
        return result;
    }
}
