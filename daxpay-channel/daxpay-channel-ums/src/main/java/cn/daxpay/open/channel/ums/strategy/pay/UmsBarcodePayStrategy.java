package cn.daxpay.open.channel.ums.strategy.pay;

import cn.daxpay.open.channel.ums.service.direct.UmsDirectConfigAssembler;
import cn.daxpay.open.channel.ums.service.payment.pay.UmsPayService;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.springframework.stereotype.Service;

@Service
public class UmsBarcodePayStrategy extends AbsUmsPayStrategy {

    public UmsBarcodePayStrategy(UmsPayService service, UmsDirectConfigAssembler assembler) {
        super(service, assembler);
    }

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.UMS_BARCODE;
    }
}
