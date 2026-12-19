package cn.daxpay.open.payment.admin.dao.dashboard;

import org.apache.ibatis.annotations.Select;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminTradeReportMapperTest {

    @Test
    void excludesDeletedPaymentAndRefundRows() {
        int statements = 0;
        for (var method : AdminTradeReportMapper.class.getDeclaredMethods()) {
            var select = method.getAnnotation(Select.class);
            if (select == null) {
                continue;
            }
            statements++;
            String sql = String.join(" ", select.value());
            String alias = sql.contains("FROM pay_trade t") ? "t." : "";
            assertTrue(sql.contains("WHERE " + alias + "deleted = false"), method.getName());
        }
        assertTrue(statements > 0);
    }
}
