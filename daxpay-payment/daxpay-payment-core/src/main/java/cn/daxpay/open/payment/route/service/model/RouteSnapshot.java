package cn.daxpay.open.payment.route.service.model;

/// # 路由快照
///
/// 记录一笔订单已落定的通道商户与支付能力, 供重入/重试时沿用首次选路结果,
/// 避免同一笔订单在不同时机按路由策略选到不同通道商户(资金落点不可中途变更)。
/// 由 [cn.daxpay.open.payment.route.service.runtime.PayRouteService#resolve] 的快照重载消费:
/// 快照非空时按「直接指定」路径解析, 不再查应用路由策略。
///
/// @param channelMchNo 通道商户号(首次选路的资金落点)
/// @param capability   支付能力编码(决定通道凭证与支付形态)
public record RouteSnapshot(String channelMchNo, String capability) {
}
