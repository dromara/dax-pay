package cn.daxpay.open.channel.ums.strategy.sync;

import cn.daxpay.open.channel.ums.service.direct.UmsDirectConfigAssembler;
import cn.daxpay.open.channel.ums.service.payment.sync.UmsSyncService;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.springframework.stereotype.Service;

@Service
public class UmsBarcodeSyncStrategy extends AbsUmsSyncStrategy {

    public UmsBarcodeSyncStrategy(UmsSyncService service, UmsDirectConfigAssembler assembler) {
        super(service, assembler);
    }

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.UMS_BARCODE;
    }
}
