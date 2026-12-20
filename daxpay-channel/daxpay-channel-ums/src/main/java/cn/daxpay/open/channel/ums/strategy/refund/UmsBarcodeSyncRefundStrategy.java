package cn.daxpay.open.channel.ums.strategy.refund;

import cn.daxpay.open.channel.ums.service.direct.UmsDirectConfigAssembler;
import cn.daxpay.open.channel.ums.service.payment.refund.UmsRefundSyncService;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import org.springframework.stereotype.Service;

@Service
public class UmsBarcodeSyncRefundStrategy extends AbsUmsSyncRefundStrategy {

    public UmsBarcodeSyncRefundStrategy(UmsRefundSyncService service, UmsDirectConfigAssembler assembler) {
        super(service, assembler);
    }

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.UMS_BARCODE;
    }
}
