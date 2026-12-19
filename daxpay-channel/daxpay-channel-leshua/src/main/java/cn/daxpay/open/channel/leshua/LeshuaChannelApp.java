package cn.daxpay.open.channel.leshua;

import cn.daxpay.open.channel.leshua.dao.isv.LeshuaIsvKeyConfigManager;
import cn.daxpay.open.payment.common.check.checker.IsvKeyBindingChecker;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/// # 乐刷支付实现
///
@AutoConfiguration
@ConfigurationPropertiesScan
@MapperScan(annotationClass = Mapper.class)
@ComponentScan
public class LeshuaChannelApp {

    @Bean
    IsvKeyBindingChecker leshuaKeyBindingChecker(LeshuaIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.LESHUA_PAY, (product, sandbox) -> manager
                .findByProductAndSandbox(product, sandbox)
                .map(key -> StrUtil.isAllNotBlank(key.getTradeKey(), key.getNotifyKey(), key.getSignType()))
                .orElse(false));
    }
}
