package cn.daxpay.open.payment.common.check.checker;

import cn.daxpay.open.payment.common.check.model.ProductBindingCheckItem;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;

import java.util.List;
import java.util.function.BiPredicate;

/// 产品级凭证只读检查。各通道按实际支付使用的产品和环境查询，运营端仅接收配置状态。
public record IsvKeyBindingChecker(ProductEnum product, BiPredicate<String, Boolean> configured)
        implements ProductBindingChecker {

    @Override
    public String getProduct() {
        return product.getCode();
    }

    @Override
    public List<ProductBindingCheckItem> check() {
        return check(false);
    }

    @Override
    public List<ProductBindingCheckItem> check(boolean sandbox) {
        // 服务商凭证
        return List.of(ProductBindingCheckItem.of(getProduct() + ".credentials",
                "channelHealth.credentials", "channelHealth.credentials",
                configured.test(getProduct(), sandbox), "openKeyConfig"));
    }
}
