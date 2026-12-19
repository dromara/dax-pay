package cn.daxpay.open.payment.merchant.service.channel;

import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.dto.LabelValue;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckResult;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantConfigCheckService;
import cn.daxpay.open.payment.common.check.channel.ChannelMerchantRef;
import cn.daxpay.open.payment.device.terminal.dao.ChannelTerminalManager;
import cn.daxpay.open.payment.device.terminal.dao.TerminalChannelBindManager;
import cn.daxpay.open.payment.device.terminal.entity.DeviceChannelTerminal;
import cn.daxpay.open.payment.masterdata.service.channel.PayChannelService;
import cn.daxpay.open.payment.masterdata.result.channel.PayChannelResult;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.dao.gateway.GatewayCashierItemManager;
import cn.daxpay.open.payment.merchant.dao.gateway.GatewayPayClientEnvManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.merchant.entity.gateway.GatewayCashierItem;
import cn.daxpay.open.payment.merchant.entity.gateway.GatewayPayClientEnv;
import cn.daxpay.open.payment.merchant.param.channel.ChannelMerchantEditParam;
import cn.daxpay.open.payment.merchant.param.channel.ChannelMerchantQuery;
import cn.daxpay.open.payment.merchant.result.channel.ChannelMerchantOptionResult;
import cn.daxpay.open.payment.merchant.result.channel.ChannelMerchantResult;
import cn.daxpay.open.payment.route.dao.basic.PayRouteBasicConfigManager;
import cn.daxpay.open.payment.route.dao.scene.PayRouteSceneConfigManager;
import cn.daxpay.open.payment.route.entity.basic.PayRouteBasicConfig;
import cn.daxpay.open.payment.route.entity.scene.PayRouteSceneConfig;
import cn.daxpay.open.payment.strategy.PaymentStrategyFactory;
import cn.daxpay.open.payment.strategy.merchant.ChannelMerchantCleanupStrategy;
import cn.daxpay.open.payment.strategy.product.AbsProductStrategy;
import cn.daxpay.open.payment.trade.alloc.group.service.AllocGroupCleanupService;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import cn.daxpay.open.payment.merchant.enums.CashierItemResolveModeEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.PayCapabilityEnum;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/// # 通道商户管理
///
@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelMerchantService {
    private final UnsettledBusinessGuard unsettledBusinessGuard;
    private final ChannelMerchantManager channelMerchantManager;
    private final TransService transService;
    private final PayChannelService payChannelService;
    private final ChannelMerchantConfigCheckService channelMerchantConfigCheckService;

    // === 删除通道商户所需的级联 Manager ===

    // 路由配置（按 channelMchNo 关联）
    private final PayRouteSceneConfigManager payRouteSceneConfigManager;
    private final PayRouteBasicConfigManager payRouteBasicConfigManager;
    // 网关配置子表（DIRECT 模式按 channelMchNo 关联）
    private final GatewayPayClientEnvManager gatewayPayClientEnvManager;
    private final GatewayCashierItemManager gatewayCashierItemManager;
    // 通道终端台账（按 channelMchNo 关联）
    private final ChannelTerminalManager channelTerminalManager;
    // 系统终端-通道终端绑定（冗余 channelMchNo 列, 随台账同批清理防孤儿绑定）
    private final TerminalChannelBindManager terminalChannelBindManager;
    // 分账组与成员（按 channelMchNo 关联）
    private final AllocGroupCleanupService allocGroupCleanupService;

    /// 分页
    public PageResult<ChannelMerchantResult> page(PageParam pageParam, ChannelMerchantQuery query){
        var upstream = query.getUpstreamMchNo();
        var matches = upstream == null || upstream.isBlank() ? null :
                channelMerchantConfigCheckService.findByUpstream(query.getMchNo(), query.getProduct(), upstream);
        PageResult<ChannelMerchantResult> pageResult = MpUtil.toPageResult(channelMerchantManager.page(pageParam, query, matches));
        fillEnvStatus(pageResult.getRecords());
        // 批量填充配置完整性状态(一次聚合调用, 无 N+1)
        fillConfigCheck(pageResult.getRecords());
        // 翻译商户名称(mchNo -> mchName, 走系统 @Trans 机制)
        transService.translate(pageResult);
        return pageResult;
    }

    /// 通道商户下拉选项(远程搜索)
    ///
    /// 只返回识别字段, 不做环境/配置完整性填充(下拉高频调用, 避免逐行策略解析);
    /// 关键字匹配通道商户名称/通道商户号; 运营端无商户上下文, 显式按 mchNo 过滤。
    public PageResult<ChannelMerchantOptionResult> options(String keyword, String mchNo,
                                                           boolean includeDisabled, Integer limit) {
        int size = limit == null ? 20 : Math.min(Math.max(limit, 1), 50);
        String kw = StrUtil.trimToNull(keyword);
        LambdaQueryWrapper<ChannelMerchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(mchNo), ChannelMerchant::getMchNo, mchNo)
                .eq(!includeDisabled, ChannelMerchant::getEnable, true);
        if (kw != null) {
            wrapper.and(w -> w.like(ChannelMerchant::getChannelMerchantName, kw)
                    .or().like(ChannelMerchant::getChannelMchNo, kw));
        }
        wrapper.orderByDesc(ChannelMerchant::getCreateTime)
                .orderByDesc(ChannelMerchant::getId);
        Page<ChannelMerchant> page = new Page<>(1, size);
        page.setSearchCount(true);
        channelMerchantManager.page(page, wrapper);
        List<ChannelMerchantOptionResult> records = page.getRecords().stream()
                .map(item -> new ChannelMerchantOptionResult()
                        .setChannelMchNo(item.getChannelMchNo())
                        .setChannelMerchantName(item.getChannelMerchantName())
                        .setProduct(item.getProduct())
                        .setEnable(item.getEnable()))
                .collect(Collectors.toList());
        return new PageResult<ChannelMerchantOptionResult>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(size)
                .setCurrent(1);
    }

    /// 查询详情
    public ChannelMerchantResult findById(Long id){
        ChannelMerchantResult result = channelMerchantManager.findById(id)
                .map(ChannelMerchant::toResult)
                // 通道: 通道商户不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        fillEnvStatus(List.of(result));
        // 批量填充配置完整性状态
        fillConfigCheck(List.of(result));
        // 翻译商户名称
        transService.translate(result);
        return result;
    }

    /// 根据商户号查询通道（开源版不按商户权限过滤，返回全部通道；mchNo 保留以兼容接口）
    public List<PayChannelResult> dropdownByMchNo(String mchNo) {
        return payChannelService.listAll();
    }

    /// 编辑
    public void update(ChannelMerchantEditParam param){
        // 通道: 通道商户不存在
        var mchInfo = channelMerchantManager.findById(param.getId()).orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        mchInfo.setChannelMerchantName(param.getChannelMerchantName());
        channelMerchantManager.updateById(mchInfo);
    }

    /// 删除通道商户（逻辑删除，删除即注销）
    ///
    /// 策略：
    /// - **删除即注销**：历史终态交易不阻塞，存在未结业务时拒绝注销
    /// - 删除前对主表脱敏（名称替换为已删除标记并强制停用，防库内残留敏感信息）
    /// - 按 `channelMchNo` 级联逻辑删除所有平台配置类子表
    /// - 各通道子模块扩展数据通过 [PaymentStrategyFactory#findOptionallyByProduct] 按产品查找
    ///   [ChannelMerchantCleanupStrategy] 策略清理（未实现的通道跳过）
    ///
    /// 历史数据处理：
    /// - 历史订单的 `channel_mch_no` 冗余原样保留，仍可追溯到本行（主表行未物理删除）
    /// - 通道凭证随删除清理，删除后历史订单无法再经本平台退款/关单/同步
    ///
    /// 设计权衡：
    /// - 路由 `pay_route_*` 与 `gateway_*` 子表均按 `channelMchNo` 强关联，主表删除后必须清理避免脏数据
    /// - 通道扩展表（`XxxChannelMerchant` + `XxxKeyConfig`）由各通道子模块通过 SPI 自清理（含密钥字段清空），
    ///   未实现 SPI 的通道留孤儿数据（主表已删、路由不再命中，对业务无影响）
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id){
        // 通道: 通道商户不存在
        var mchInfo = channelMerchantManager.lambdaQuery().eq(ChannelMerchant::getId, id).last("FOR UPDATE").oneOpt()
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        String channelMchNo = mchInfo.getChannelMchNo();
        unsettledBusinessGuard.checkChannel(mchInfo.getMchNo(), channelMchNo);

        // 1. 删除前脱敏: 名称替换为已删除标记并强制停用(历史订单冗余数据不受影响)
        channelMerchantManager.sanitizeByChannelMchNo(channelMchNo);

        // 2. 平台配置类级联清理（按 channelMchNo）
        payRouteSceneConfigManager.deleteByField(PayRouteSceneConfig::getChannelMchNo, channelMchNo);
        payRouteBasicConfigManager.deleteByField(PayRouteBasicConfig::getChannelMchNo, channelMchNo);
        gatewayPayClientEnvManager.deleteByField(GatewayPayClientEnv::getChannelMchNo, channelMchNo);
        gatewayCashierItemManager.deleteByField(GatewayCashierItem::getChannelMchNo, channelMchNo);
        channelTerminalManager.deleteByField(DeviceChannelTerminal::getChannelMchNo, channelMchNo);
        terminalChannelBindManager.deleteByChannelMchNo(channelMchNo);
        // 分账组与成员(按通道商户归属, 主表删除后不再可分账)
        allocGroupCleanupService.deleteByChannelMchNo(channelMchNo);

        // 3. 通道扩展表 + KeyConfig 清理（按 product 一对一,未实现策略的通道静默跳过）
        PaymentStrategyFactory.findOptionallyByProduct(mchInfo.getProduct(), ChannelMerchantCleanupStrategy.class)
                .ifPresent(strategy -> strategy.deleteByChannelMchNo(channelMchNo));

        // 4. 主表逻辑删
        channelMerchantManager.deleteById(id);
    }

    /// 按商户号注销名下全部通道商户(商户注销级联入口)
    ///
    /// 逐个走 [#delete] 完整链路(主表脱敏 + 平台配置级联 + 通道扩展表密钥清理),
    /// 替代旧版裸删主表口径, 消除「单删走完整清理/商户注销捎带删只清主表」的双轨不一致;
    /// 路由子表(pay_route_basic/scene_config)亦随 delete 链路按 channelMchNo 一并清理。
    /// 全量取数不限沙箱环境(注销清理须覆盖沙箱与生产两种环境商户)。
    @Transactional(rollbackFor = Exception.class)
    public void deleteByMchNo(String mchNo){
        channelMerchantManager.findAllByMchNo(mchNo)
                .forEach(channelMerchant -> delete(channelMerchant.getId()));
    }

    /// 根据商户和支付产品查询通道商户号列表, 多数支付通道配置使用
    public List<LabelValue> dropdown(String mchNo, String product){
        return channelMerchantManager.findAllByMchNoAndProduct(mchNo, product).stream()
                .map(mch -> new LabelValue(mch.getChannelMerchantName(), mch.getChannelMchNo()))
                .toList();
    }

    /// 根据商户号查询所有通道商户
    public List<ChannelMerchantResult> findAllByMchNo(String mchNo){
        List<ChannelMerchantResult> results = channelMerchantManager.findAllByMchNo(mchNo).stream()
                .map(ChannelMerchant::toResult)
                .toList();
        fillEnvStatus(results);
        // 批量填充配置完整性状态
        fillConfigCheck(results);
        return results;
    }

    /// 批量填充沙箱支持标志
    ///
    /// - sandbox: 直接读实体固化的字段(创建时按当时产品 activeEnv 写入, 之后不再随产品切换改变)
    /// - sandboxSupport: 该产品是否支持沙箱(决定前端是否显示环境标签), 来自 pay_md_product
    ///
    /// 注意: 不再填充"产品当前 activeEnv"到商户 Result。
    /// 商户环境信息以固化的 [ChannelMerchantResult#isSandbox] 为准;
    /// 产品当前生效环境属于产品级状态(可通过产品配置接口查询), 不应冗余到商户 Result 上。
    private void fillEnvStatus(List<ChannelMerchantResult> results) {
        if (results.isEmpty()) {
            return;
        }
        Set<String> products = results.stream()
                .map(ChannelMerchantResult::getProduct)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (products.isEmpty()) {
            return;
        }
        // 沙箱支持标志(来自产品策略声明, 与产品配置页/产品列表页同源, 决定前端是否显示环境标签)
        // 不再读 DB pay_md_product.sandbox 列, 避免种子数据与策略声明不一致导致前端环境标签丢失
        Map<String, Boolean> sandboxMap = products.stream()
                .collect(Collectors.toMap(
                        code -> code,
                        code -> {
                            AbsProductStrategy strategy = resolveStrategy(code);
                            return Objects.nonNull(strategy) && strategy.isSandbox();
                        },
                        (a, b) -> a));
        results.forEach(r -> r.setSandboxSupport(sandboxMap.getOrDefault(r.getProduct(), false)));
    }

    /// 按产品编码获取产品策略, 不存在则返回 null
    /// 与 [PayProductService#resolveStrategy] / [PayProductConfigService#resolveStrategy] 同源
    private AbsProductStrategy resolveStrategy(String productCode) {
        if (!PaymentStrategyFactory.existsByProduct(productCode, AbsProductStrategy.class)) {
            return null;
        }
        return PaymentStrategyFactory.createByProduct(productCode, AbsProductStrategy.class);
    }

    /// 批量填充通道商户配置完整性状态
    ///
    /// - 结果存在: configured=true 已配齐 / false 待配置(附缺失字段码清单)
    /// - 结果缺失(无检查器实现/检查器异常降级): 两字段保持 null, 前端不渲染
    /// - 与启用状态解耦: enable=false 的行照常检查, 状态展示不因停用而缺失
    ///
    /// 从 Result 构建引用快照免回查实体, 一次分页一次聚合调用(内部再按产品分批), 无 N+1。
    private void fillConfigCheck(List<ChannelMerchantResult> results) {
        if (results.isEmpty()) {
            return;
        }
        List<ChannelMerchantRef> refs = results.stream()
                .map(r -> new ChannelMerchantRef()
                        .setId(r.getId())
                        .setMchNo(r.getMchNo())
                        .setChannelMchNo(r.getChannelMchNo())
                        .setProduct(r.getProduct())
                        .setSandbox(r.isSandbox())
                        .setEnable(Boolean.TRUE.equals(r.getEnable())))
                .toList();
        Map<Long, ChannelMerchantConfigCheckResult> checkMap = channelMerchantConfigCheckService.batchCheckByRefs(refs);
        // 与网关运行时一致，只统计直接指定商户及能力的场景路由、收银台支付项
        var nos = refs.stream().filter(ref -> {
            var check = checkMap.get(ref.getId());
            return check != null && check.getUsableCapabilities() != null;
        }).map(ChannelMerchantRef::getChannelMchNo).toList();
        Map<String, LinkedHashSet<String>> used = new HashMap<>();
        if (!nos.isEmpty()) {
            payRouteSceneConfigManager.lambdaQuery().in(PayRouteSceneConfig::getChannelMchNo, nos).list()
                    .forEach(row -> used.computeIfAbsent(row.getChannelMchNo(), k -> new LinkedHashSet<>())
                            .add(row.getCapability()));
            // 聚合扫码直接指定的环境行；按支付方式选择的行没有通道商户号
            gatewayPayClientEnvManager.lambdaQuery().in(GatewayPayClientEnv::getChannelMchNo, nos).list()
                    .forEach(row -> used.computeIfAbsent(row.getChannelMchNo(), k -> new LinkedHashSet<>())
                            .add(row.getCapability()));
            gatewayCashierItemManager.lambdaQuery().in(GatewayCashierItem::getChannelMchNo, nos)
                    .eq(GatewayCashierItem::getResolveMode, CashierItemResolveModeEnum.DIRECT.getCode()).list()
                    .forEach(row -> used.computeIfAbsent(row.getChannelMchNo(), k -> new LinkedHashSet<>())
                            .add(row.getCapability()));
        }
        // 只按产品策略声明的支付能力判断，不把其它通道或非支付能力算入缺失
        Map<String, Set<String>> supported = new HashMap<>();
        refs.stream().map(ChannelMerchantRef::getProduct).distinct().forEach(product -> {
            var strategy = resolveStrategy(product);
            if (strategy != null) {
                var required = strategy.wxAppRequiredCapabilities();
                supported.put(product, strategy.methodCapabilityMapping().values().stream()
                        .flatMap(List::stream)
                        .filter(cap -> required == null || !cap.getCode().startsWith("wechat_") || required.contains(cap))
                        .map(PayCapabilityEnum::getCode).collect(Collectors.toSet()));
            }
        });
        results.forEach(r -> {
            ChannelMerchantConfigCheckResult checkResult = checkMap.get(r.getId());
            if (Objects.nonNull(checkResult)) {
                r.setUpstreamMchNo(checkResult.getUpstreamMchNo());
                var available = checkResult.getUsableCapabilities();
                var missing = checkResult.unresolved(used.get(r.getChannelMchNo()), supported.get(r.getProduct()));
                r.setUnresolvedCapabilities(missing);
                boolean alert = !checkResult.isConfigured() || !missing.isEmpty();
                boolean hint = available != null && available.isEmpty();
                r.setConfigStatus(alert ? "alert" : hint ? "hint" : "pass");
                r.setConfigured(!alert && !hint);
                r.setMissingFields(checkResult.getMissingFields());
            }
        });
    }

    /// 更新启用状态
    public void updateEnable(Long id, Boolean enable){
        // 通道: 通道商户不存在
        var mchInfo = channelMerchantManager.findById(id).orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        mchInfo.setEnable(enable);
        channelMerchantManager.updateById(mchInfo);
    }

}
