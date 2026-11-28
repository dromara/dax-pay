package cn.daxpay.open.payment.strategy.complaint;

import cn.daxpay.open.platform.core.exception.business.UnsupportedAbilityException;
import cn.hutool.extra.spring.SpringUtil;
import lombok.experimental.UtilityClass;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 投诉策略工厂工具类
///
/// 内部维护 `channel → AbsComplaintStrategy bean` 索引, 懒加载且仅构建一次。
/// 工厂结构:
/// 仍按通道(而非支付产品/投诉平台)选型, 未实现投诉能力的通道不在索引中;
/// 通道可接入的投诉平台由策略 [AbsComplaintStrategy#getPlatforms] 声明, 平台差异在策略内部处理。
@UtilityClass
public class ComplaintStrategyFactory {

    /// 通道 → 策略索引缓存: 首次访问时原子构建
    private static final ConcurrentHashMap<String, AbsComplaintStrategy> INDEX = new ConcurrentHashMap<>();

    private static Map<String, AbsComplaintStrategy> buildIndex() {
        return SpringUtil.getBeansOfType(AbsComplaintStrategy.class).values().stream()
                .collect(Collectors.toMap(
                        AbsComplaintStrategy::getChannel,
                        Function.identity(),
                        (a, b) -> a,
                        ConcurrentHashMap::new));
    }

    /// 根据通道编码获取投诉策略
    ///
    /// @param channel 通道编码
    /// @return 投诉策略
    /// @throws UnsupportedAbilityException 通道未实现投诉能力
    public static AbsComplaintStrategy create(String channel) {
        AbsComplaintStrategy strategy = INDEX.computeIfAbsent(channel, c -> buildIndex().get(c));
        if (strategy == null) {
            // 不支持的能力: {0}
            throw new UnsupportedAbilityException("pay.error.unsupportedAbilityWithDetail", channel);
        }
        return strategy;
    }

    /// 软查找: 未匹配返回 [Optional#empty], 不抛异常
    public static Optional<AbsComplaintStrategy> findOptionally(String channel) {
        AbsComplaintStrategy strategy = INDEX.computeIfAbsent(channel, c -> buildIndex().get(c));
        return Optional.ofNullable(strategy);
    }
}
