package cn.daxpay.open.payment.merchant.service.channel;

import cn.daxpay.open.payment.merchant.dao.channel.UnsettledBusinessMapper;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.scripting.xmltags.XMLLanguageDriver;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UnsettledBusinessGuardTest {

    private final UnsettledBusinessMapper mapper = mock(UnsettledBusinessMapper.class);
    private final UnsettledBusinessGuard guard = new UnsettledBusinessGuard(mapper);

    @Test
    void refusesOnlyTheAffectedScope() {
        when(mapper.existsPending("M", null, null)).thenReturn(true);
        when(mapper.existsPending("M", "A", null)).thenReturn(true);
        when(mapper.existsPending("M", null, "C")).thenReturn(true);
        assertThrows(BizInfoException.class, () -> guard.checkMerchant("M"));
        assertThrows(BizInfoException.class, () -> guard.checkApp("M", "A"));
        assertThrows(BizInfoException.class, () -> guard.checkChannel("M", "C"));
        assertDoesNotThrow(() -> guard.checkApp("M", "B"));
        assertDoesNotThrow(() -> guard.checkChannel("M", "D"));
    }

    @Test
    void blankIdentifiersCannotExpandDeletionScope() {
        assertThrows(BizInfoException.class, () -> guard.checkApp("M", " "));
        assertThrows(BizInfoException.class, () -> guard.checkChannel("M", null));
        assertThrows(BizInfoException.class, () -> guard.checkMerchant(null));
        verifyNoInteractions(mapper);
    }

    @Test
    void concurrentDeletionStopsCreationWhenConfigurationIsGone() {
        when(mapper.lockForCreation("M", "A", "C")).thenReturn(true).thenReturn(null);
        assertDoesNotThrow(() -> guard.lockForCreation("M", "A", "C"));
        assertThrows(BizInfoException.class, () -> guard.lockForCreation("M", "A", "C"));
    }

    @Test
    void renderedSqlSeparatesPreOrdersFromRoutedOrdersAndKeepsLegacyScope() throws Exception {
        String preOrder = sql("lockForCreation", "A", null);
        assertTrue(preOrder.contains("FOR SHARE"));
        assertTrue(preOrder.contains("JOIN mch_app_info"));
        assertFalse(preOrder.contains("JOIN mch_channel_merchant"));
        assertTrue(sql("lockForCreation", "A", "C").contains("JOIN mch_channel_merchant"));
        String app = sql("existsPending", "A", null);
        assertTrue(app.contains("nullif(trim(app_id), '') IS NULL"));
        assertTrue(app.contains("t.trade_type = 'gateway'"));
        assertTrue(app.contains("pay_transfer_order_wechat"));
        assertTrue(app.contains("pay_transfer_order_alipay"));
        assertTrue(app.contains("pay_transfer_order_douyin"));
        assertTrue(app.contains("o.kind = t.container_channel AND o.id = t.container_id AND o.mch_no = t.mch_no"));
        assertTrue(app.contains("status = 'progress'"));
        assertTrue(app.contains("handle_status = 'pending'"));
        assertFalse(sql("existsPending", null, "C").contains("nullif(trim(app_id)"));
    }

    private String sql(String method, String app, String channel) throws Exception {
        var query = UnsettledBusinessMapper.class.getMethod(method, String.class, String.class, String.class)
                .getAnnotation(Select.class).value()[0];
        var source = new XMLLanguageDriver().createSqlSource(new Configuration(), query, Map.class);
        var args = new HashMap<String, Object>();
        args.put("mchNo", "M");
        args.put("appId", app);
        args.put("channelMchNo", channel);
        return source.getBoundSql(args).getSql();
    }
}
