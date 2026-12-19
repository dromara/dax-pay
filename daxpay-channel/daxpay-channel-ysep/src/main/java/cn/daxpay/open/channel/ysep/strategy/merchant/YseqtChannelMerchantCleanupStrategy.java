package cn.daxpay.open.channel.ysep.strategy.merchant;

import cn.daxpay.open.channel.ysep.dao.YsepKeyConfigManager;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.springframework.stereotype.Service;

/// e企通商户删除时同样清空敏感凭证，再逻辑删除密钥行。
@Service
public class YseqtChannelMerchantCleanupStrategy extends YsepChannelMerchantCleanupStrategy {

    public YseqtChannelMerchantCleanupStrategy(YsepKeyConfigManager manager) {
        super(manager);
    }

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.YSEQT_PAY;
    }
}
