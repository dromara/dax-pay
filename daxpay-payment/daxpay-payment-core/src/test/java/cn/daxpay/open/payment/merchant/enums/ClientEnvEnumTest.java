package cn.daxpay.open.payment.merchant.enums;

import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientEnvEnumTest {

    @Test
    void environmentCodesAreDistinctFromPaymentProducts() {
        for (var env : ClientEnvEnum.values()) {
            assertSame(env, ClientEnvEnum.findByCode(env.getCode()));
        }
        assertThrows(DataNotExistException.class, () -> ClientEnvEnum.findByCode("wechat_pay"));
    }
}
