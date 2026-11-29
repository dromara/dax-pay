package cn.daxpay.open.payment.trade.alloc.auto.service;

import cn.daxpay.open.payment.merchant.dao.appinfo.MchAppInfoManager;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.appinfo.MchAppInfo;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.payment.trade.alloc.auto.convert.AllocAutoRuleConvert;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoRuleManager;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoRule;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoRuleBatchParam;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoRuleParam;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoRuleResult;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupManager;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 自动分账规则服务
///
/// 入口为支付应用「收款场景设置」的自动分账卡片: 按应用列举规则([#listByApp]),
/// 按应用批量保存([#saveBatch], 全量覆盖)。配置粒度为「应用 + 通道商户」, 单行保存走 upsert
/// (唯一索引 uk_pay_alloc_auto_rule_app): 已存在则只更新分账组/开关/延迟, 不存在则新增;
/// 应用与通道商户组合保存后不可变更。
///
/// 校验口径:
/// - 通道商户须存在, 商户端还须属于当前商户;
/// - 应用须存在且归属该通道商户所属商户(防跨商户配置);
/// - 支付产品须支持分账(服务商产品与未实现分账策略的通道拒绝, 与分账组/发起同口径);
/// - 分账组须存在且属于该通道商户(组按通道商户隔离, 跨通道商户引用必错);
/// - 延迟秒数 0~604800, 实际落库值为与通道最小间隔取大后的值。
///
/// 打标与执行两条热路径([#existsEnabled] / [#findEnabled])忽略租户:
/// 应用号全局唯一, 且下单打标在支付主链路内不得被租户拦截器抛错阻断(详见 DAO 说明)。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocAutoRuleService {

    /// 默认延迟秒数(30 分钟: 覆盖主要退款窗口)
    public static final int DEFAULT_DELAY_SECONDS = 1800;

    /// 延迟秒数上限(7 天)
    public static final int MAX_DELAY_SECONDS = 604800;

    private final AllocAutoRuleManager allocAutoRuleManager;
    private final AllocGroupManager allocGroupManager;
    private final ChannelMerchantManager channelMerchantManager;
    private final MchAppInfoManager mchAppInfoManager;
    private final AllocCapabilityService allocCapabilityService;

    // ===== 打标与执行 =====

    /// 是否存在启用的规则(下单打标用)
    ///
    /// 下单链路按"路由到的通道商户 + 应用号"判定, 命中即把订单置为分账订单;
    /// 该判定不得抛错, 实现为存在性查询且忽略租户。
    public boolean existsEnabled(String appId, String channelMchNo) {
        if (StrUtil.isBlank(appId) || StrUtil.isBlank(channelMchNo)) {
            return false;
        }
        return allocAutoRuleManager.existsEnabled(appId, channelMchNo);
    }

    /// 查询启用的规则(自动分账建任务用, 无启用规则返回 null)
    public AllocAutoRule findEnabled(String appId, String channelMchNo) {
        if (StrUtil.isBlank(appId) || StrUtil.isBlank(channelMchNo)) {
            return null;
        }
        return allocAutoRuleManager.findEnabled(appId, channelMchNo).orElse(null);
    }

    // ===== 规则维护 =====

    /// 按应用查询规则列表(应用「收款场景设置」自动分账卡片)
    ///
    /// mchNo 非空时只返回属于该商户的规则(商户端防越权, 与单行保存同语义); 运营端传 null 不限商户。
    public List<AllocAutoRuleResult> listByApp(String appId, String mchNo) {
        if (StrUtil.isBlank(appId)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.appId.notBlank");
        }
        List<AllocAutoRule> rules = allocAutoRuleManager.findByAppId(appId);
        if (mchNo != null) {
            rules = rules.stream().filter(rule -> Objects.equals(rule.getMchNo(), mchNo)).toList();
        }
        return this.toResults(rules);
    }

    /// 按应用批量保存规则(全量覆盖: 提交集合即该应用最终保留的规则, 未提交的通道商户规则逻辑删除)
    ///
    /// 每行复用 [#save] 的归属/产品/分账组校验与 upsert 落库, 行内应用号统一用顶层 param 的 appId 覆盖;
    /// rules 为 null 或空即清空该应用全部规则。返回保存后的全部规则。
    @Transactional(rollbackFor = Exception.class)
    public List<AllocAutoRuleResult> saveBatch(AllocAutoRuleBatchParam param, String mchNo) {
        String appId = param.getAppId();
        if (StrUtil.isBlank(appId)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.appId.notBlank");
        }
        List<AllocAutoRuleParam> rows = param.getRules() == null ? List.of() : param.getRules();
        // 逐行保存(同类自调用不另开事务, 由本方法外层事务统一覆盖)
        List<String> submittedChannelMchNos = new ArrayList<>(rows.size());
        for (AllocAutoRuleParam row : rows) {
            row.setAppId(appId);
            this.save(row, mchNo);
            submittedChannelMchNos.add(row.getChannelMchNo());
        }
        // 全量覆盖: 应用下未提交的通道商户规则逻辑删除(已建任务不受影响, 执行时按规则已删除跳过)
        for (AllocAutoRule rule : allocAutoRuleManager.findByAppId(appId)) {
            if (!submittedChannelMchNos.contains(rule.getChannelMchNo())) {
                allocAutoRuleManager.deleteById(rule.getId());
            }
        }
        return this.toResults(allocAutoRuleManager.findByAppId(appId));
    }

    /// 保存规则(按 appId + channelMchNo upsert)
    @Transactional(rollbackFor = Exception.class)
    public AllocAutoRuleResult save(AllocAutoRuleParam param, String mchNo) {
        String appId = param.getAppId();
        String channelMchNo = param.getChannelMchNo();
        if (StrUtil.isBlank(channelMchNo)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "validation.field.channelMchNo.notBlank");
        }
        ChannelMerchant channelMch = this.requireChannelMerchant(channelMchNo);
        // 商户端强制上下文: 通道商户必须属于当前商户
        if (mchNo != null && !Objects.equals(channelMch.getMchNo(), mchNo)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupChannelMchMismatch");
        }
        // 应用归属校验: 应用须属于通道商户所属商户(防跨商户配置)
        MchAppInfo app = mchAppInfoManager.findByAppId(appId)
                .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE,
                        "error.payment.merchant.specifiedAppConfigNotFound"));
        if (!Objects.equals(app.getMchNo(), channelMch.getMchNo())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.assist.mchNotOwnApp");
        }
        // 产品分账能力校验(服务商产品与未实现分账策略的通道拒绝)
        this.requireAllocProduct(channelMch);
        // 分账组归属校验: 组须属于该通道商户且未删除(逻辑删除行查不到即视为已删除)
        if (param.getGroupId() == null) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.groupNo.notBlank");
        }
        AllocGroup group = allocGroupManager.findById(param.getGroupId())
                .orElseThrow(() -> new DataNotExistException("pay.error.alloc.groupNotFound"));
        if (!Objects.equals(group.getChannelMchNo(), channelMchNo)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupChannelMchMismatch");
        }
        // 延迟秒数: 入参范围校验 + 与通道最小间隔取大(避免规则配得比通道允许的更早)
        int delaySeconds = param.getDelaySeconds() != null ? param.getDelaySeconds() : DEFAULT_DELAY_SECONDS;
        if (delaySeconds < 0) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "validation.field.delaySeconds.min");
        }
        if (delaySeconds > MAX_DELAY_SECONDS) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "validation.field.delaySeconds.max");
        }
        int effectiveDelay = Math.max(delaySeconds, this.resolveMinDelaySeconds(channelMch));
        boolean enabled = !Boolean.FALSE.equals(param.getEnabled());
        AllocAutoRule rule = allocAutoRuleManager.findByAppIdAndChannelMchNo(appId, channelMchNo).orElse(null);
        if (rule == null) {
            rule = new AllocAutoRule()
                    .setAppId(appId)
                    .setChannelMchNo(channelMchNo)
                    .setGroupId(group.getId())
                    .setEnabled(enabled)
                    .setDelaySeconds(effectiveDelay);
            // 商户号独立赋值(父类 setter 返回 MchBaseEntity, 禁止链式)
            rule.setMchNo(channelMch.getMchNo());
            allocAutoRuleManager.save(rule);
        } else {
            // 已存在: 只更新组/开关/延迟, 应用与通道商户组合不变
            rule.setGroupId(group.getId());
            rule.setEnabled(enabled);
            rule.setDelaySeconds(effectiveDelay);
            allocAutoRuleManager.updateById(rule);
        }
        return this.toResults(List.of(rule)).getFirst();
    }

    // ===== 内部方法 =====

    /// 结果装配(应用名与分账组编号/名称批量补充, 一页最多十几行, 两次批量查足够)
    private List<AllocAutoRuleResult> toResults(List<AllocAutoRule> rules) {
        if (rules == null || rules.isEmpty()) {
            return List.of();
        }
        List<String> appIds = rules.stream().map(AllocAutoRule::getAppId)
                .filter(StrUtil::isNotBlank).distinct().toList();
        Map<String, MchAppInfo> appMap = appIds.isEmpty()
                ? Map.of()
                : mchAppInfoManager.findAllByFields(MchAppInfo::getAppId, appIds).stream()
                        .collect(Collectors.toMap(MchAppInfo::getAppId, Function.identity(), (a, b) -> a));
        List<Long> groupIds = rules.stream().map(AllocAutoRule::getGroupId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, AllocGroup> groupMap = groupIds.isEmpty()
                ? Map.of()
                : allocGroupManager.findAllByIds(groupIds).stream()
                        .collect(Collectors.toMap(AllocGroup::getId, Function.identity(), (a, b) -> a));
        return rules.stream().map(rule -> {
            AllocAutoRuleResult result = AllocAutoRuleConvert.CONVERT.toResult(rule);
            Optional.ofNullable(appMap.get(rule.getAppId())).ifPresent(app -> result.setAppName(app.getAppName()));
            Optional.ofNullable(groupMap.get(rule.getGroupId())).ifPresent(group -> {
                result.setGroupNo(group.getGroupNo());
                result.setGroupName(group.getName());
            });
            return result;
        }).collect(Collectors.toList());
    }

    /// 取通道商户
    private ChannelMerchant requireChannelMerchant(String channelMchNo) {
        return channelMerchantManager.findByChannelMchNo(channelMchNo)
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.route.error.channelMchNotExist", channelMchNo));
    }

    /// 取通道商户支付产品并校验支持分账「配置」(规则维护: 服务商产品可配置, 与分账组同口径;
    /// 执行时仍由分账组解析与发起链路按产品级收口拦截)
    private ProductEnum requireAllocProduct(ChannelMerchant channelMch) {
        ProductEnum product = ProductEnum.findByCodeOrNull(channelMch.getProduct());
        // 产品编码为空/未知, 或所属通道未实现分账策略, 均按不支持分账处理;
        // 服务商产品(wechat_isv/alipay_isv)在此放行, 规则可先配置
        if (product == null || !allocCapabilityService.supportsConfig(product)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.channelNotSupport");
        }
        return product;
    }

    /// 该通道商户的支付成功后最小分账间隔(秒, 策略声明; 无策略按 0)
    private int resolveMinDelaySeconds(ChannelMerchant channelMch) {
        ProductEnum product = ProductEnum.findByCodeOrNull(channelMch.getProduct());
        if (product == null) {
            return 0;
        }
        return AllocStrategyFactory.findOptionally(product.getChannel())
                .map(AbsAllocStrategy::getMinDelaySecondsAfterPay)
                .orElse(0);
    }
}
