package cn.daxpay.open.channel.hkrt;

import cn.daxpay.open.channel.hkrt.dao.isv.HkrtIsvKeyConfigManager;
import cn.daxpay.open.payment.common.check.checker.IsvKeyBindingChecker;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/// # 海科融通支付实现
///
@AutoConfiguration
@ConfigurationPropertiesScan
@MapperScan(annotationClass = Mapper.class)
@ComponentScan
public class HkrtChannelApp {

    @Bean
    IsvKeyBindingChecker hkrtKeyBindingChecker(HkrtIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.HKRT_PAY, (product, sandbox) -> manager
                .findByProductAndSandbox(product, sandbox)
                .map(key -> StrUtil.isAllNotBlank(key.getAgentNo(), key.getAccessId(), key.getAccessKey()))
                .orElse(false));
    }
}
