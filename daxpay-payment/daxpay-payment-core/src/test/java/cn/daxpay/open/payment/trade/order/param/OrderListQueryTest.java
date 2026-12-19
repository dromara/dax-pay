package cn.daxpay.open.payment.trade.order.param;

import cn.daxpay.open.payment.trade.alloc.param.AllocOrderQuery;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderListQueryTest {

    @Test
    void defaultsAndInvalidInputsUseStableCreationOrder() {
        var query = new NormalPayOrderQuery();
        assertEquals("ORDER BY create_time DESC NULLS LAST, id DESC", sql(query));
        query.setOrderSortField("postedAmount");
        query.setOrderSortDirection("asc");
        assertEquals("ORDER BY create_time DESC NULLS LAST, id DESC", sql(query));
        query.setOrderSortField("amount");
        query.setOrderSortDirection("invalid");
        assertEquals("ORDER BY create_time DESC NULLS LAST, id DESC", sql(query));
    }

    @Test
    void appliesOnlyWhitelistedFields() {
        var query = new PayTradeQuery();
        query.setOrderSortField("refundableBalance");
        query.setOrderSortDirection("asc");
        assertEquals("ORDER BY refundable_balance ASC NULLS LAST, id DESC", sql(query));
        var alloc = new AllocOrderQuery();
        alloc.setOrderSortField("finishTime");
        alloc.setOrderSortDirection("desc");
        assertEquals("ORDER BY finish_time DESC NULLS LAST, id DESC", sql(alloc));
    }

    @Test
    void retainsMerchantFilterAndGrantScopeWithoutSortingAsFilter() {
        var query = new NormalPayOrderQuery();
        query.setMchNo("M1");
        query.setOrderSortField("amount");
        query.setOrderSortDirection("asc");
        QueryWrapper<Object> wrapper = QueryGenerator.generator(query);
        wrapper.in("mch_no", List.of("M1", "M2"));
        String sql = query.applyOrder(wrapper).getCustomSqlSegment();
        assertTrue(sql.startsWith("WHERE (mch_no = "), sql);
        assertTrue(sql.contains(" AND mch_no IN "), sql);
        assertTrue(sql.endsWith("ORDER BY amount ASC NULLS LAST, id DESC"), sql);
        assertEquals(3, wrapper.getParamNameValuePairs().size());
    }

    @Test
    void normalOrderNumberFiltersTheBusinessContainer() {
        var query = new NormalPayOrderQuery();
        query.setOrderNo("P001");
        assertTrue(sql(query).contains("order_no LIKE"));
    }

    private String sql(OrderListQuery query) {
        return query.applyOrder(QueryGenerator.generator(query)).getCustomSqlSegment().trim();
    }
}
