package cn.daxpay.open.channel.vbill;

import cn.daxpay.open.channel.vbill.dao.isv.VbillIsvKeyConfigManager;
import cn.daxpay.open.payment.common.check.checker.IsvKeyBindingChecker;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/// # 随行付支付实现
///
@AutoConfiguration
@ConfigurationPropertiesScan
@MapperScan(annotationClass = Mapper.class)
@ComponentScan
public class VbillChannelApp {

    @Bean
    IsvKeyBindingChecker vbillKeyBindingChecker(VbillIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.VBILL_PAY, (product, sandbox) -> manager
                .findByProductAndSandbox(product, sandbox)
                .map(key -> StrUtil.isAllNotBlank(key.getOrgId(), key.getPrivateKey(), key.getPublicKey()))
                .orElse(false));
    }
}
