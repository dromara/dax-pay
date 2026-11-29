package cn.daxpay.open.payment.trade.alloc.runtime.service;

import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyFactory;
import cn.daxpay.open.payment.trade.alloc.enums.AllocCapabilityEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/// # 分账能力判定服务
///
/// 下单链路的分账能力收口: 判定支付产品所属通道是否支持分账。
/// 判定依据为通道白名单(该通道是否已实现 [AbsAllocStrategy] 策略,
/// 当前为微信/支付宝/抖音三通道)。
///
/// 产品维度再收一层: 服务商产品(wechat_isv/alipay_isv)仅有接收方档案与直连通道策略,
/// 无独立分账策略, 凭证组装固定走直连模式必然失败, 故发起层面判定不支持(显式拦截);
/// 分账组/自动规则等配置维护走 [AllocCapabilityService#supportsConfig], 服务商产品已放行(2026-11-28)。
///
/// 产品不支持时的处理策略为降级不阻断: 交易分账状态记为
/// [cn.daxpay.open.payment.trade.alloc.enums.TradeAllocStatusEnum#UNSUPPORTED],
/// 出站参数不再透传分账标识, 支付按普通收款完成。
///
/// 增量能力(多次分账 [AllocCapabilityEnum#MULTI] / 独立完结 [AllocCapabilityEnum#FINISH])
/// 由策略 [AbsAllocStrategy#getCapabilities] 声明: 未声明 MULTI 的通道为"单次即完结"档,
/// 分账发起后剩余资金即解冻, 不可追加分账。
///
/// 注意: 白名单是必要条件而非充分条件——通道商户还须在通道侧开通分账权限
/// (如微信 profit_sharing 权限), 否则带分账标识的支付请求会被通道拒绝;
/// 该权限属商户自身配置, 系统不做链路级校验(设计决策, 见
/// `_doc/design/码牌分账与分账降级设计.md`)。
@Service
public class AllocCapabilityService {

    /// 无独立分账策略的服务商产品(产品→通道映射后应到直连策略, 用服务商凭证发起必失败)
    private static final Set<ProductEnum> UNSUPPORTED_PRODUCTS = Set.of(
            ProductEnum.WECHAT_ISV,
            ProductEnum.ALIPAY_ISV);

    /// 通道是否支持分账(基础能力: 存在策略实现)
    public boolean supports(String channel) {
        return AllocStrategyFactory.findOptionally(channel).isPresent();
    }

    /// 支付产品是否支持分账(产品维度收口: 服务商产品一律不支持, 其余按所属通道策略判定)
    ///
    /// @param product 支付产品(为空视为不支持)
    public boolean supports(ProductEnum product) {
        if (Objects.isNull(product) || UNSUPPORTED_PRODUCTS.contains(product)) {
            return false;
        }
        return this.supports(product.getChannel());
    }

    /// 支付产品是否支持分账配置(分账组/自动规则等维护动作)
    ///
    /// 配置层只按所属通道是否实现分账策略判定, 不拦截服务商产品: 服务商产品的接收方档案
    /// (alipay_isv/wechat_isv)与组成员比例同样可维护, 组数据可先行配置。
    /// 与 [#supports(ProductEnum)] 的差别仅在发起层面: 服务商产品暂无独立分账策略,
    /// 发起分账仍按产品级收口拒绝(见 [AllocStartService] 的发起前校验)。
    ///
    /// @param product 支付产品(为空视为不支持)
    public boolean supportsConfig(ProductEnum product) {
        if (Objects.isNull(product)) {
            return false;
        }
        return this.supports(product.getChannel());
    }

    /// 通道是否具备指定增量能力(多次分账/独立完结等; 无策略 = 不具备任何能力)
    public boolean supports(String channel, AllocCapabilityEnum capability) {
        Optional<AbsAllocStrategy> strategyOpt = AllocStrategyFactory.findOptionally(channel);
        return strategyOpt.map(strategy -> strategy.supports(capability)).orElse(false);
    }
}
