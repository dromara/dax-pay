package cn.daxpay.open.channel.hmpay;

import cn.daxpay.open.channel.hmpay.dao.isv.HmpayIsvKeyConfigManager;
import cn.daxpay.open.payment.common.check.checker.IsvKeyBindingChecker;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/// # 河马付(杉德)支付实现(主应用侧)
///
/// 主应用通过声明式 HTTP 客户端([HmpayChannelClient])调用子应用 dax-pay-channel-two 完成实际通道交互。
/// 本模块不含杉德签名实现, 验签/签名/HTTP 调用均由子应用承担(SDK 隔离)。
@AutoConfiguration
@ConfigurationPropertiesScan
@MapperScan(annotationClass = Mapper.class)
@ComponentScan
public class HmpayChannelApp {

    @Bean
    IsvKeyBindingChecker hmpayKeyBindingChecker(HmpayIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.HM_PAY, (product, sandbox) -> manager
                .findByProductAndSandbox(product, sandbox)
                .map(key -> StrUtil.isAllNotBlank(key.getSandAppId(), key.getPrivateKey(), key.getPublicKey()))
                .orElse(false));
    }
}
