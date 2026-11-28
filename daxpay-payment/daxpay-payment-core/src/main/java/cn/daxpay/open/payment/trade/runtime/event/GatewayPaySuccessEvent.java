package cn.daxpay.open.payment.trade.runtime.event;

import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import lombok.Data;
import lombok.experimental.Accessors;

/// # 网关订单支付成功事件
///
/// 由 [cn.daxpay.open.payment.trade.runtime.service.pay.common.PayUniHandleService#afterSuccess]
/// 在网关单(聚合扫码/收银台/码牌)支付成功后发布, 覆盖回调/同步/人工确认全部成功路径。
/// 监听方与发布方同线程同事务同步执行; [PayUniHandleService] 各成功路径均会调用 afterSuccess,
/// 同一笔单可能重复收到本事件, 监听方必须自行幂等。
///
/// 用途: 网关容器上的功能域(自动分账建任务等)挂支付成功钩子走本事件,
/// 与 [NormalPaySuccessEvent] 对称, 避免 pay 核心反向依赖功能域装配成环。
@Data
@Accessors(chain = true)
public class GatewayPaySuccessEvent {

    /// 支付成功的网关业务单(含 appId/allocation 标记, 供监听方判定是否自动分账)
    private GatewayPayOrder order;
}
