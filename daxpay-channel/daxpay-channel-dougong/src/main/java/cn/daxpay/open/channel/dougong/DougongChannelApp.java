package cn.daxpay.open.channel.dougong;

import cn.daxpay.open.channel.dougong.dao.isv.DougongIsvKeyConfigManager;
import cn.daxpay.open.payment.common.check.checker.IsvKeyBindingChecker;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/// # 斗拱(汇付天下)支付实现(主应用侧)
///
/// 主应用通过声明式 HTTP 客户端([DougongChannelClient])调用子应用 dax-pay-channel-two 完成实际通道交互。
/// 本模块不含汇付 SDK 依赖, 验签/签名/SDK 调用均由子应用承担(SDK 隔离)。
@AutoConfiguration
@ConfigurationPropertiesScan
@MapperScan(annotationClass = Mapper.class)
@ComponentScan
public class DougongChannelApp {

    @Bean
    IsvKeyBindingChecker dougongKeyBindingChecker(DougongIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.DOUGONG_PAY, (product, sandbox) ->
                hasCredentials(manager));
    }

    @Bean
    IsvKeyBindingChecker huifuEcnyKeyBindingChecker(DougongIsvKeyConfigManager manager) {
        return new IsvKeyBindingChecker(ProductEnum.HUIFU_ECNY, (product, sandbox) ->
                hasCredentials(manager));
    }

    /// 数字人民币和斗拱共用 DougongIsvConfigAssembler，交易和回调都读取斗拱产品的密钥。
    private boolean hasCredentials(DougongIsvKeyConfigManager manager) {
        return manager.findByProduct(ProductEnum.DOUGONG_PAY.getCode())
                .map(key -> StrUtil.isAllNotBlank(key.getSysId(), key.getProductId(), key.getPrivateKey(), key.getDgPublicKey()))
                .orElse(false);
    }
}
