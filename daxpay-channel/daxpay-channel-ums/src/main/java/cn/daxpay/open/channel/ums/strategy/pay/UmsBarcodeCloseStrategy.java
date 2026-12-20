package cn.daxpay.open.channel.ums.strategy.pay;

import cn.daxpay.open.channel.ums.service.direct.UmsDirectConfigAssembler;
import cn.daxpay.open.channel.ums.service.payment.close.UmsCloseService;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.springframework.stereotype.Service;

@Service
public class UmsBarcodeCloseStrategy extends AbsUmsCloseStrategy {

    public UmsBarcodeCloseStrategy(UmsCloseService service, UmsDirectConfigAssembler assembler) {
        super(service, assembler);
    }

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.UMS_BARCODE;
    }
}
