package cn.daxpay.open.payment.common.check.channel;

import java.util.List;
import java.util.Map;
import java.util.Set;

/// # 通道商户级配置完整性检查器接口(SPI)
///
/// 每个通道模块为自己的产品实现一个检查器(多产品模块返回多个产品码), 标注 `@Component`
/// 后由通道模块的 `AutoConfiguration.imports` 装配链自动注册, 经
/// [ChannelMerchantConfigCheckService] 按产品路由收集, 无需改动各模块 App 类。
///
/// 与产品级 [cn.daxpay.open.payment.common.check.checker.ProductBindingChecker] 互补:
/// - 后者检查"产品级共享配置"(服务商密钥等, 全平台一份)
/// - 本接口检查"通道商户行级配置"(该通道商户自己的绑定/密钥是否配齐)
///
/// 判定必须**只读**: 禁止复用带懒建(写库落空行)副作用的 `XxxKeyConfigService.findByChannelMchNo`
/// 类方法, 一律走 Manager 批量查询(继承 `BaseManager` 的 `lambdaQuery()`)。
/// 双环境并存的密钥表(按 channelMchNo+sandbox 或 product+sandbox 建行)须携带
/// [ChannelMerchantRef#isSandbox] 条件。
public interface ChannelMerchantConfigChecker {

    /// 该检查器负责的产品码集合(多产品模块如 wechat 返回 wechat_pay+wechat_isv)
    Set<String> getProducts();

    /// 在当前商户范围按上游号反查，未接入的通道不参与搜索
    default List<String> findByUpstream(String mchNo, String keyword) {
        return List.of();
    }

    /// 批量检查, 返回 key=通道商户 id 的结果 Map
    ///
    /// 契约: 入参内每个通道商户 id 都必须有对应结果项; 实现内部按 batch 查询(每类表一次),
    /// 不得对入参逐行查库(避免 N+1)。执行异常由聚合服务捕获降级, 实现内无需自行兜底。
    Map<Long, ChannelMerchantConfigCheckResult> batchCheck(List<ChannelMerchantRef> merchants);
}
