package cn.daxpay.open.payment.trade.alloc.auto.dao;

import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoRule;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// # 自动分账规则管理器
///
/// 打标与执行两条热路径的查询([#existsEnabled] / [#findEnabled])标注 [IgnoreTenant]:
/// 应用号全局唯一(uk_pay_alloc_auto_rule_app 为 app_id + channel_mch_no), 单独按应用号判定不存在跨商户串号,
/// 且下单打标发生在支付主链路内, 不得因上下文未装载被租户拦截器 fail-closed 抛错阻断支付。
@Repository
public class AllocAutoRuleManager extends BaseManager<AllocAutoRuleMapper, AllocAutoRule> {

    /// 按应用号 + 通道商户号查询规则(租户隔离, 规则配置维护用)
    public Optional<AllocAutoRule> findByAppIdAndChannelMchNo(String appId, String channelMchNo) {
        return lambdaQuery()
                .eq(AllocAutoRule::getAppId, appId)
                .eq(AllocAutoRule::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 按应用号查询该应用的全部规则(租户隔离, 按主键升序稳定排列)
    public List<AllocAutoRule> findByAppId(String appId) {
        return lambdaQuery()
                .eq(AllocAutoRule::getAppId, appId)
                .orderByAsc(AllocAutoRule::getId)
                .list();
    }

    /// 是否存在启用的规则(下单打标用, 忽略租户)
    ///
    /// 注意: 忽略租户依赖 Spring 代理, 必须由外部 Bean 调用, 同类自调用不生效。
    @IgnoreTenant
    public boolean existsEnabled(String appId, String channelMchNo) {
        return lambdaQuery()
                .eq(AllocAutoRule::getAppId, appId)
                .eq(AllocAutoRule::getChannelMchNo, channelMchNo)
                .eq(AllocAutoRule::getEnabled, true)
                .exists();
    }

    /// 查询启用的规则(自动分账建任务用, 忽略租户)
    @IgnoreTenant
    public Optional<AllocAutoRule> findEnabled(String appId, String channelMchNo) {
        return lambdaQuery()
                .eq(AllocAutoRule::getAppId, appId)
                .eq(AllocAutoRule::getChannelMchNo, channelMchNo)
                .eq(AllocAutoRule::getEnabled, true)
                .oneOpt();
    }
}
