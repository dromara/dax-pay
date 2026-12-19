package cn.daxpay.open.channel.union.service;

import cn.daxpay.open.channel.union.dao.UnionKeyConfigManager;
import cn.daxpay.open.channel.union.entity.UnionKeyConfig;
import cn.daxpay.open.channel.union.param.UnionChannelMerchantCreateParam;
import cn.daxpay.open.payment.masterdata.dao.product.PayProductConfigManager;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UnionChannelMerchantServiceTest {

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void credentialsUseTheSameEnvironmentAsTheMerchant(boolean sandbox) {
        var merchants = mock(ChannelMerchantManager.class);
        var products = mock(PayProductConfigManager.class);
        var keys = mock(UnionKeyConfigManager.class);
        when(products.isSandboxActive("union_pay")).thenReturn(sandbox);
        new UnionChannelMerchantService(merchants, products, keys).create(new UnionChannelMerchantCreateParam()
                .setMchNo("M1").setProduct("union_pay").setMerId("U1").setChannelMerchantName("银联测试"));

        var merchantCaptor = ArgumentCaptor.forClass(ChannelMerchant.class);
        var keyCaptor = ArgumentCaptor.forClass(UnionKeyConfig.class);
        verify(merchants).save(merchantCaptor.capture());
        verify(keys).save(keyCaptor.capture());
        var merchant = merchantCaptor.getValue();
        var key = keyCaptor.getValue();
        assertEquals(sandbox, merchant.isSandbox());
        assertEquals(Boolean.valueOf(sandbox), key.getSandbox());
        assertEquals("M1", key.getMchNo());
        String no = merchant.getChannelMchNo();
        assertEquals(no, key.getChannelMchNo());
        when(merchants.findByMchNoAndChannelMchNo("M1", no)).thenReturn(Optional.of(merchant));
        when(keys.findByChannelMchNoAndSandbox(no, sandbox)).thenReturn(Optional.of(key));
        var assembler = new UnionConfigAssembler(new UnionKeyConfigService(keys, merchants), merchants);
        var credential = assembler.buildConfig("M1", no, null);
        assertEquals("U1", credential.getMerId());
        assertEquals(sandbox, credential.isSandbox());
    }
}
