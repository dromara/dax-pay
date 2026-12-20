package cn.daxpay.open.channel.lakala.service.isv;

import cn.daxpay.open.channel.lakala.dao.isv.LakalaIsvChannelMerchantManager;
import cn.daxpay.open.channel.lakala.entity.isv.LakalaIsvChannelMerchant;
import cn.daxpay.open.channel.lakala.entity.isv.LakalaIsvKeyConfig;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LakalaIsvConfigAssemblerTest {

    @Test
    void missingStoreIdDoesNotIntroducePlaceholder() {
        var merchants = Mockito.mock(LakalaIsvChannelMerchantManager.class);
        var keys = Mockito.mock(LakalaIsvKeyConfigService.class);
        var merchant = new LakalaIsvChannelMerchant().setTermNo("T001").setLakalaMchNo("M001");
        Mockito.when(merchants.findByChannelMchNo("CH001")).thenReturn(Optional.of(merchant));
        Mockito.when(keys.getByProductForPay(ProductEnum.LAKALA_PAY.getCode(), false))
                .thenReturn(new LakalaIsvKeyConfig());

        var assembler = new LakalaIsvConfigAssembler(merchants, keys, null, null);
        var credential = assembler.buildConfig("M001", "CH001", null);
        assertEquals("T001", credential.getTermNo());
        assertNull(credential.getStoreId());
    }
}
