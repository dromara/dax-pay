package cn.daxpay.open.payment.common.check.channel;

import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.hutool.core.collection.CollUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/// # 通道商户配置完整性检查聚合服务
///
/// 自动收集所有 [ChannelMerchantConfigChecker] 实现, 按产品码路由到对应检查器
/// (范式同 ProductBindingCheckService)。
///
/// 结果语义(调用方按此渲染):
/// - 结果 Map 中存在该项: `configured` 表达已配置/待配置(附缺失字段码)
/// - 结果 Map 中不存在该项(无检查器实现或检查器异常降级): 未实现检查, 前端不渲染
///
/// 查询为只读批量操作, 每个产品一次 `batchCheck`(内部再按表分批), 无 N+1。
@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelMerchantConfigCheckService {

    private final List<ChannelMerchantConfigChecker> checkers;

    /// 批量检查通道商户配置完整性
    ///
    /// @param merchants 通道商户实体列表(分页/详情/商户全量均可, 内部按产品分组)
    /// @return key=通道商户 id; 无检查器实现的产品的 id 不出现在结果中
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchant> merchants) {
        if (CollUtil.isEmpty(merchants)) {
            return new HashMap<>();
        }
        return batchCheckByRefs(merchants.stream().map(ChannelMerchantRef::of).toList());
    }

    /// 批量检查(引用快照入参, 供已有 Result/DTO 列表的调用方免回查实体)
    ///
    /// @return key=通道商户 id; 无检查器实现的产品的 id 不出现在结果中
    public Map<Long, ChannelMerchantConfigCheckResult> batchCheckByRefs(List<ChannelMerchantRef> refs) {
        Map<Long, ChannelMerchantConfigCheckResult> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(refs)) {
            return resultMap;
        }
        // 按产品分组路由, 每个检查器一次批量调用
        Map<String, List<ChannelMerchantRef>> refsByProduct = refs.stream()
                .collect(Collectors.groupingBy(ChannelMerchantRef::getProduct));
        refsByProduct.forEach((product, productRefs) -> {
            ChannelMerchantConfigChecker checker = findChecker(product);
            if (Objects.isNull(checker)) {
                // 该产品无检查器实现(或 PROD 下 DEV-only 模块未装配): 不产出结果, 前端不渲染
                return;
            }
            try {
                resultMap.putAll(checker.batchCheck(productRefs));
            } catch (Exception e) {
                // 单检查器异常降级: 该产品全部跳过, 不影响其他产品
                log.warn("通道商户配置检查器执行失败 product={} checker={} error={}",
                        product, checker.getClass().getSimpleName(), e.getMessage());
            }
        });
        return resultMap;
    }

    /// 单个通道商户检查(详情场景), 无检查器实现返回 null
    public ChannelMerchantConfigCheckResult check(ChannelMerchant merchant) {
        return batchCheck(List.of(merchant)).get(merchant.getId());
    }

    /// 按产品码查找检查器(未实现返回 null)
    public List<String> findByUpstream(String mchNo, String product, String keyword) {
        return checkers.stream()
                .filter(checker -> cn.hutool.core.util.StrUtil.isBlank(product) || checker.getProducts().contains(product))
                .flatMap(checker -> checker.findByUpstream(mchNo, keyword.trim()).stream())
                .distinct().toList();
    }

    private ChannelMerchantConfigChecker findChecker(String product) {
        return checkers.stream()
                .filter(c -> c.getProducts().contains(product))
                .findFirst()
                .orElse(null);
    }
}
