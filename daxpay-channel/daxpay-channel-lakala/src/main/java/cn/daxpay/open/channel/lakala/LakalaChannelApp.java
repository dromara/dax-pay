package cn.daxpay.open.channel.lakala;

import cn.daxpay.open.channel.lakala.dao.isv.LakalaIsvKeyConfigManager;
import cn.daxpay.open.payment.common.check.checker.IsvKeyBindingChecker;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/// # 拉卡拉支付实现
///
@AutoConfiguration
@ConfigurationPropertiesScan
@MapperScan(annotationClass = Mapper.class)
@ComponentScan
public class LakalaChannelApp {

    @Bean
    IsvKeyBindingChecker lakalaKeyBindingChecker(LakalaIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.LAKALA_PAY, (product, sandbox) -> manager
                .findByProductAndSandbox(product, sandbox)
                .map(key -> StrUtil.isAllNotBlank(key.getLklAppId(), key.getMchSerialNo(), key.getPrivateKey(), key.getPublicKey()))
                .orElse(false));
    }

    @Bean
    IsvKeyBindingChecker lakalaMossKeyBindingChecker(LakalaIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.LAKALA_MOSS, (product, sandbox) -> manager
                .findByProductAndSandbox(product, sandbox)
                .map(key -> StrUtil.isAllNotBlank(key.getLklAppId(), key.getPrivateKey()))
                .orElse(false));
    }
}
