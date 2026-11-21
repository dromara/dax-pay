package cn.daxpay.open.payment.trade.order.handler;

import cn.daxpay.open.payment.testsupport.JacksonTestSupport;
import cn.daxpay.open.payment.unipay.param.trade.pay.GoodsDetail;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.postgresql.util.PGobject;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 订单商品明细 jsonb 类型处理器测试
///
/// 覆盖 jsonb 写参数类型与列表反序列化, 防止回退到 setString 触发
/// "column is of type jsonb but expression is of type character varying"。
class GoodsDetailJsonbTypeHandlerTest {

    @BeforeAll
    static void initJackson() {
        JacksonTestSupport.init();
    }

    @Test
    @DisplayName("商品明细写入按 jsonb 类型绑定")
    void setNonNullParameter_shouldBindJsonb() throws Exception {
        PreparedStatement ps = mock(PreparedStatement.class);
        GoodsDetail goods = new GoodsDetail();
        goods.setGoodsId("G001");
        goods.setGoodsName("测试商品");
        goods.setQuantity(2);
        goods.setUnitPrice(50L);

        new GoodsDetailJsonbTypeHandler().setNonNullParameter(ps, 3, List.of(goods), null);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(ps).setObject(eq(3), captor.capture());
        PGobject jsonb = (PGobject) captor.getValue();
        assertEquals("jsonb", jsonb.getType());
        assertTrue(jsonb.getValue().contains("\"goodsId\":\"G001\""));
        assertTrue(jsonb.getValue().contains("\"quantity\":2"));
    }

    @Test
    @DisplayName("商品明细读取反序列化为列表")
    void getNullableResult_shouldParseList() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getString("goods_detail"))
                .thenReturn("[{\"goodsId\":\"G001\",\"goodsName\":\"测试商品\",\"quantity\":2,\"unitPrice\":50}]");

        List<GoodsDetail> goodsList = new GoodsDetailJsonbTypeHandler().getNullableResult(rs, "goods_detail");

        assertNotNull(goodsList);
        assertEquals(1, goodsList.size());
        assertEquals("G001", goodsList.getFirst().getGoodsId());
        assertEquals(2, goodsList.getFirst().getQuantity());
        assertEquals(50L, goodsList.getFirst().getUnitPrice());
    }
}
