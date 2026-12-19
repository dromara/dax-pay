package cn.daxpay.open.channel.fuyou;

import cn.daxpay.open.channel.fuyou.dao.isv.FuyouIsvKeyConfigManager;
import cn.daxpay.open.payment.common.check.checker.IsvKeyBindingChecker;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/// # 富友支付实现
///
/// 主应用侧通道模块, 通过声明式 HTTP 客户端调用子应用 dax-pay-channel-two 的富友通道接口,
/// 并管理服务商密钥配置、支付策略注册、回调处理。
@AutoConfiguration
@ConfigurationPropertiesScan
@MapperScan(annotationClass = Mapper.class)
@ComponentScan
public class FuyouChannelApp {

    @Bean
    IsvKeyBindingChecker fuyouKeyBindingChecker(FuyouIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.FUYOU_PAY, (product, sandbox) ->
                hasCredentials(manager, product, sandbox));
    }

    @Bean
    IsvKeyBindingChecker fuyouPartnerKeyBindingChecker(FuyouIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.FUYOU_PARTNER, (product, sandbox) ->
                hasCredentials(manager, product, sandbox));
    }

    private boolean hasCredentials(FuyouIsvKeyConfigManager manager, String product, boolean sandbox) {
        return manager.findByProductAndSandbox(product, sandbox)
                .map(key -> StrUtil.isAllNotBlank(key.getFyAppId(), key.getPrivateKey(), key.getPublicKey()))
                .orElse(false);
    }
}
