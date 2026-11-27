package cn.daxpay.open.payment.trade.runtime.service.lookup;

import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.PayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/// # 开放 API 单号解析单测
///
/// 覆盖: 平台单号双号兼容(tradeNo/容器 orderNo)、商户单号双容器、通道单号多命中、
/// 网关未支付无资金交易、二义性、归属校验与不存在错误码。
@ExtendWith(MockitoExtension.class)
class PayTradeLookupServiceTest {

    private static final String MCH = "M100";

    @Mock
    private PayTradeManager payTradeManager;

    @Mock
    private NormalPayOrderManager normalPayOrderManager;

    @Mock
    private GatewayPayOrderManager gatewayPayOrderManager;

    @InjectMocks
    private PayTradeLookupService service;

    private PayTrade trade;
    private NormalPayOrder normalOrder;
    private GatewayPayOrder gatewayOrder;

    @BeforeEach
    void setUp() {
        trade = new PayTrade();
        trade.setMchNo(MCH);
        trade.setStatus("processing");

        normalOrder = new NormalPayOrder();
        normalOrder.setMchNo(MCH);
        normalOrder.setStatus("wait_pay");

        gatewayOrder = new GatewayPayOrder();
        gatewayOrder.setMchNo(MCH);
        gatewayOrder.setStatus("wait_pay");
    }

    @Test
    @DisplayName("平台单号命中资金交易号: 按 tradeType 反查普通容器")
    void resolveByTradeNo_normal() {
        trade.setTradeNo("PAY1");
        trade.setTradeType(PayTradeTypeEnum.NORMAL.getCode());
        trade.setContainerId(11L);
        normalOrder.setId(11L);
        normalOrder.setOrderNo("ORD1");
        normalOrder.setBizOrderNo("B1");
        when(payTradeManager.findByTradeNoAndMch("PAY1", MCH)).thenReturn(Optional.of(trade));
        when(normalPayOrderManager.findById(11L)).thenReturn(Optional.of(normalOrder));

        var ref = service.resolveContainer(MCH, "PAY1", null, null);

        assertEquals(PayTradeTypeEnum.NORMAL, ref.tradeType());
        assertSame(normalOrder, ref.normal());
        assertSame(trade, ref.trade());
        assertEquals("wait_pay", ref.containerStatus());
    }

    @Test
    @DisplayName("平台单号命中网关资金交易: 按 tradeType 反查网关容器")
    void resolveByTradeNo_gateway() {
        trade.setTradeNo("PAY2");
        trade.setTradeType(PayTradeTypeEnum.GATEWAY.getCode());
        trade.setContainerId(21L);
        gatewayOrder.setId(21L);
        gatewayOrder.setOrderNo("ORD2");
        gatewayOrder.setBizOrderNo("B2");
        when(payTradeManager.findByTradeNoAndMch("PAY2", MCH)).thenReturn(Optional.of(trade));
        when(gatewayPayOrderManager.findById(21L)).thenReturn(Optional.of(gatewayOrder));

        var ref = service.resolveContainer(MCH, "PAY2", null, null);

        assertEquals(PayTradeTypeEnum.GATEWAY, ref.tradeType());
        assertSame(gatewayOrder, ref.gateway());
        assertSame(trade, ref.trade());
    }

    @Test
    @DisplayName("平台单号未命中交易号时按普通容器单号兜底, 且允许无资金交易(未发起支付)")
    void resolveByNormalOrderNo_withoutTrade() {
        normalOrder.setId(12L);
        normalOrder.setOrderNo("ORD12");
        normalOrder.setBizOrderNo("B12");
        when(payTradeManager.findByTradeNoAndMch("ORD12", MCH)).thenReturn(Optional.empty());
        when(normalPayOrderManager.findByOrderNoAndMch("ORD12", MCH)).thenReturn(Optional.of(normalOrder));
        when(payTradeManager.findByContainerIdAndMch(12L, PayTradeTypeEnum.NORMAL.getCode(), MCH))
                .thenReturn(Optional.empty());

        var ref = service.resolveContainer(MCH, "ORD12", null, null);

        assertEquals(PayTradeTypeEnum.NORMAL, ref.tradeType());
        assertNull(ref.trade());
    }

    @Test
    @DisplayName("网关预下单单号: 平台单号可命中, 无资金交易")
    void resolveByGatewayOrderNo_withoutTrade() {
        gatewayOrder.setId(22L);
        gatewayOrder.setOrderNo("ORD22");
        gatewayOrder.setBizOrderNo("B22");
        when(payTradeManager.findByTradeNoAndMch("ORD22", MCH)).thenReturn(Optional.empty());
        when(normalPayOrderManager.findByOrderNoAndMch("ORD22", MCH)).thenReturn(Optional.empty());
        when(gatewayPayOrderManager.findByOrderNoAndMch("ORD22", MCH)).thenReturn(Optional.of(gatewayOrder));
        when(payTradeManager.findByContainerIdAndMch(22L, PayTradeTypeEnum.GATEWAY.getCode(), MCH))
                .thenReturn(Optional.empty());

        var ref = service.resolveContainer(MCH, "ORD22", null, null);

        assertEquals(PayTradeTypeEnum.GATEWAY, ref.tradeType());
        assertSame(gatewayOrder, ref.gateway());
        assertNull(ref.trade());
    }

    @Test
    @DisplayName("商户订单号只在网关容器命中: 返回网关容器")
    void resolveByBizOrderNo_gatewayOnly() {
        gatewayOrder.setId(23L);
        gatewayOrder.setOrderNo("ORD23");
        gatewayOrder.setBizOrderNo("B23");
        trade.setTradeNo("PAY23");
        trade.setTradeType(PayTradeTypeEnum.GATEWAY.getCode());
        trade.setContainerId(23L);
        when(normalPayOrderManager.findByBizOrderNoAndMch("B23", MCH)).thenReturn(Optional.empty());
        when(gatewayPayOrderManager.findByBizOrderNoAndMch("B23", MCH)).thenReturn(Optional.of(gatewayOrder));
        when(payTradeManager.findByContainerIdAndMch(23L, PayTradeTypeEnum.GATEWAY.getCode(), MCH))
                .thenReturn(Optional.of(trade));

        var ref = service.resolveContainer(MCH, null, "B23", null);

        assertEquals(PayTradeTypeEnum.GATEWAY, ref.tradeType());
        assertSame(trade, ref.trade());
    }

    @Test
    @DisplayName("同一商户订单号在普通/网关容器各有一单: 报二义性, 要求传平台单号")
    void resolveByBizOrderNo_ambiguous() {
        normalOrder.setId(31L);
        normalOrder.setOrderNo("ORD31");
        normalOrder.setBizOrderNo("B9");
        gatewayOrder.setId(32L);
        gatewayOrder.setOrderNo("ORD32");
        gatewayOrder.setBizOrderNo("B9");
        when(normalPayOrderManager.findByBizOrderNoAndMch("B9", MCH)).thenReturn(Optional.of(normalOrder));
        when(gatewayPayOrderManager.findByBizOrderNoAndMch("B9", MCH)).thenReturn(Optional.of(gatewayOrder));

        BizInfoException ex = assertThrows(BizInfoException.class,
                () -> service.resolveContainer(MCH, null, "B9", null));
        assertEquals(PayErrorCode.TRADE_STATUS_ERROR, ex.getCode());
        // 支付: 该业务订单号存在多笔交易
        assertEquals("pay.error.lookup.bizOrderNoAmbiguous", ex.getMessage());
    }

    @Test
    @DisplayName("同步定位资金交易: 容器存在但未开始支付时报状态错误")
    void resolveTrade_withoutTrade_shouldThrowStatusError() {
        normalOrder.setId(13L);
        normalOrder.setOrderNo("ORD13");
        normalOrder.setBizOrderNo("B13");
        when(payTradeManager.findByTradeNoAndMch("ORD13", MCH)).thenReturn(Optional.empty());
        when(normalPayOrderManager.findByOrderNoAndMch("ORD13", MCH)).thenReturn(Optional.of(normalOrder));
        when(payTradeManager.findByContainerIdAndMch(13L, PayTradeTypeEnum.NORMAL.getCode(), MCH))
                .thenReturn(Optional.empty());

        BizInfoException ex = assertThrows(BizInfoException.class,
                () -> service.resolveTrade(MCH, "ORD13", null, null));
        assertEquals(PayErrorCode.TRADE_STATUS_ERROR, ex.getCode());
        // 支付: 订单未开始支付
        assertEquals("pay.error.pay.syncNotStarted", ex.getMessage());
    }

    @Test
    @DisplayName("通道订单号单命中: 直接返回对应资金交易")
    void resolveByOutOrderNo_single() {
        trade.setTradeNo("PAY-OUT1");
        trade.setTradeType(PayTradeTypeEnum.NORMAL.getCode());
        trade.setContainerId(15L);
        normalOrder.setId(15L);
        normalOrder.setOrderNo("ORD15");
        when(payTradeManager.findByOutOrderNoAndMch("OUT1", MCH)).thenReturn(List.of(trade));
        when(normalPayOrderManager.findById(15L)).thenReturn(Optional.of(normalOrder));

        var ref = service.resolveContainer(MCH, null, null, "OUT1");

        assertEquals(PayTradeTypeEnum.NORMAL, ref.tradeType());
        assertSame(trade, ref.trade());
    }

    @Test
    @DisplayName("通道订单号多命中: 报二义性, 要求改传平台单号")
    void resolveByOutOrderNo_multiple() {
        PayTrade first = new PayTrade();
        first.setMchNo(MCH);
        first.setTradeNo("PAY1");
        first.setTradeType(PayTradeTypeEnum.NORMAL.getCode());
        PayTrade second = new PayTrade();
        second.setMchNo(MCH);
        second.setTradeNo("PAY2");
        second.setTradeType(PayTradeTypeEnum.GATEWAY.getCode());
        when(payTradeManager.findByOutOrderNoAndMch("OUT1", MCH)).thenReturn(List.of(first, second));

        BizInfoException ex = assertThrows(BizInfoException.class,
                () -> service.resolveContainer(MCH, null, null, "OUT1"));
        assertEquals(PayErrorCode.TRADE_STATUS_ERROR, ex.getCode());
        // 支付: 该通道订单号存在多笔交易
        assertEquals("pay.error.lookup.outOrderNoAmbiguous", ex.getMessage());
    }

    @Test
    @DisplayName("三号全空: 参数校验错误")
    void resolveContainer_blankParams() {
        BizInfoException ex = assertThrows(BizInfoException.class,
                () -> service.resolveContainer(MCH, " ", null, null));
        assertEquals(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, ex.getCode());
        // 支付: 支付订单号不能都为空
        assertEquals("pay.error.orderNoRequired", ex.getMessage());
    }

    @Test
    @DisplayName("全部未命中: 数据不存在 10405")
    void resolveContainer_notFound() {
        DataNotExistException ex = assertThrows(DataNotExistException.class,
                () -> service.resolveContainer(MCH, "NONE", "NONE", "NONE"));
        assertEquals(CommonErrorCode.DATA_NOT_EXIST, ex.getCode());
        // 支付: 支付订单不存在
        assertEquals("pay.error.payOrderNotExist", ex.getMessage());
    }

    @Test
    @DisplayName("容器归属与调用商户不一致: 参数校验错误(防跨商户)")
    void resolveByTradeNo_ownerMismatch() {
        trade.setTradeNo("PAY3");
        trade.setTradeType(PayTradeTypeEnum.NORMAL.getCode());
        trade.setContainerId(14L);
        normalOrder.setId(14L);
        normalOrder.setOrderNo("ORD14");
        normalOrder.setMchNo("M_OTHER");
        when(payTradeManager.findByTradeNoAndMch("PAY3", MCH)).thenReturn(Optional.of(trade));
        when(normalPayOrderManager.findById(14L)).thenReturn(Optional.of(normalOrder));

        BizInfoException ex = assertThrows(BizInfoException.class,
                () -> service.resolveContainer(MCH, "PAY3", null, null));
        assertEquals(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, ex.getCode());
        // 支付: 订单不属于当前商户
        assertEquals("pay.error.orderNotBelong", ex.getMessage());
    }
}
