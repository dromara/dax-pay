package cn.daxpay.open.payment.unipay.trade.service;

import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.lookup.PayTradeLookupService;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayOrderQueryService;
import cn.daxpay.open.payment.trade.util.UnipayPayStatusMapper;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayQueryParam;
import cn.daxpay.open.payment.unipay.result.gateway.GatewayOrderResult;
import cn.daxpay.open.payment.unipay.result.trade.pay.NormalPayOrderResult;
import cn.daxpay.open.payment.unipay.trade.convert.UnipayNormalPayOrderConvert;
import cn.daxpay.open.platform.common.i18n.util.BizErrorMessageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// # 支付订单查询服务(对外, 普通单与网关单统一)
///
/// 单号解析统一委托 [PayTradeLookupService]: 平台单号(资金交易号/容器单号)、商户订单号、
/// 通道订单号均可定位; 命中普通容器或网关容器后映射为同一出参, 由 `tradeType` 区分来源。
/// `status` 为对外统一状态([cn.daxpay.open.platform.core.enums.pay.pay.PayStatusEnum]),
/// `fundStatus`/`containerStatus` 为内部原始态, 供排查使用。
@Service
@RequiredArgsConstructor
public class NormalPayOrderQueryService {

    private final PayTradeLookupService payTradeLookupService;
    private final GatewayOrderQueryService gatewayOrderQueryService;

    /// 查询支付订单
    public NormalPayOrderResult queryPayOrder(NormalPayQueryParam param) {
        var ref = payTradeLookupService.resolveContainer(
                param.getMchNo(), param.getOrderNo(), param.getBizOrderNo(), param.getOutOrderNo());
        return Objects.equals(ref.tradeType(), PayTradeTypeEnum.GATEWAY)
                ? this.fromGateway(ref)
                : this.fromNormal(ref);
    }

    /// 普通容器 → 统一出参
    private NormalPayOrderResult fromNormal(PayTradeLookupService.ContainerRef ref) {
        NormalPayOrder order = ref.normal();
        PayTrade trade = ref.trade();
        NormalPayOrderResult result = UnipayNormalPayOrderConvert.CONVERT.toResult(order);
        result.setTradeType(PayTradeTypeEnum.NORMAL.getCode());
        result.setContainerStatus(order.getStatus());
        // 错误消息读时按请求语言重译(开放接口商户可见字段, 只改内容不改字段)
        result.setErrorMsg(BizErrorMessageUtil.render(order.getErrorKey(), order.getErrorArgs(), order.getErrorMsg()));
        if (Objects.nonNull(trade)) {
            result.setTradeNo(trade.getTradeNo());
            result.setOutOrderNo(trade.getOutOrderNo());
            result.setFundStatus(trade.getStatus());
            result.setRefundableBalance(trade.getRefundableBalance());
            // 实收金额仅在支付成功后有值(入账金额), 未支付不返回 0 以免误读
            if (Objects.equals(trade.getStatus(), PayFundStatusEnum.SUCCESS.getCode())) {
                result.setRealAmount(trade.getPostedAmount());
            }
        }
        result.setStatus(UnipayPayStatusMapper.resolve(
                result.getFundStatus(), PayTradeTypeEnum.NORMAL.getCode(), order.getStatus()));
        return result;
    }

    /// 网关容器 → 统一出参(网关主人字段经既有转换补齐, 避免两处维护)
    private NormalPayOrderResult fromGateway(PayTradeLookupService.ContainerRef ref) {
        GatewayPayOrder order = ref.gateway();
        GatewayOrderResult gateway = gatewayOrderQueryService.toResult(order);
        NormalPayOrderResult result = new NormalPayOrderResult()
                .setOrderNo(gateway.getOrderNo())
                .setBizOrderNo(gateway.getBizOrderNo())
                .setTradeNo(gateway.getTradeNo())
                .setTradeType(PayTradeTypeEnum.GATEWAY.getCode())
                .setGatewayType(gateway.getGatewayType())
                .setOutOrderNo(gateway.getOutOrderNo())
                .setTitle(gateway.getTitle())
                .setDescription(gateway.getDescription())
                .setAmount(gateway.getAmount())
                // 币种: 保留容器持久化币种(不写死 cny)
                .setCurrency(gateway.getCurrency())
                .setChannel(gateway.getChannel())
                .setMethod(gateway.getMethod())
                .setProduct(gateway.getProduct())
                .setLimitPay(order.getLimitPay())
                // 门店号: 网关容器的线下经营归属, 普通单由容器转换同名映射
                .setStoreNo(order.getStoreNo())
                .setBuyerId(order.getBuyerId())
                .setCreateTime(order.getCreateTime())
                .setPayTime(gateway.getPayTime())
                .setCloseTime(order.getCloseTime())
                .setExpiredTime(gateway.getExpiredTime())
                .setAttach(gateway.getAttach())
                // 错误消息读时按请求语言重译(开放接口商户可见字段, 只改内容不改字段)
                .setErrorMsg(BizErrorMessageUtil.render(order.getErrorKey(), order.getErrorArgs(), order.getErrorMsg()))
                .setReturnUrl(gateway.getReturnUrl())
                .setFundStatus(gateway.getFundStatus())
                .setContainerStatus(gateway.getStatus())
                .setStatus(UnipayPayStatusMapper.resolve(
                        gateway.getFundStatus(), PayTradeTypeEnum.GATEWAY.getCode(), gateway.getStatus()));
        // 可退余额/实收金额与普通单同口径: 直接取资金交易, 网关路径此前漏设导致恒为空
        PayTrade trade = ref.trade();
        if (Objects.nonNull(trade)) {
            result.setRefundableBalance(trade.getRefundableBalance());
            // 实收金额仅在支付成功后有值(入账金额), 未支付不返回 0 以免误读
            if (Objects.equals(trade.getStatus(), PayFundStatusEnum.SUCCESS.getCode())) {
                result.setRealAmount(trade.getPostedAmount());
            }
        }
        return result;
    }
}
