package cn.daxpay.open.payment.admin.service.device;

import cn.daxpay.open.payment.admin.param.device.DeviceQrCodeBatchParam;
import cn.daxpay.open.payment.device.qrcode.dao.DeviceQrCodeManager;
import cn.daxpay.open.payment.device.qrcode.entity.DeviceQrCode;
import cn.daxpay.open.payment.device.qrcode.service.DeviceQrCodeSupportService;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceQrCodeBatchTest {

    @Test
    void validateBatchNo() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            for (String value : new String[]{null, "", " "}) {
                assertEquals("{validation.field.batchNo.notBlank}", validator.validateValue(
                        DeviceQrCodeBatchParam.class, "batchNo", value).iterator().next().getMessageTemplate());
            }
            assertTrue(validator.validateValue(DeviceQrCodeBatchParam.class, "batchNo", "A".repeat(53)).isEmpty());
            for (int length : List.of(54, 64, 65)) {
                assertEquals("{validation.field.batchNo.size53}", validator.validateValue(
                        DeviceQrCodeBatchParam.class, "batchNo", "A".repeat(length)).iterator().next().getMessageTemplate());
            }
        }
    }

    @Test
    void reserveCodeSuffixAndRejectDuplicateBatch() {
        var manager = new DeviceQrCodeManager() {
            List<DeviceQrCode> saved = List.of();

            @Override
            public boolean existedByBatchNo(String batchNo) {
                return saved.stream().anyMatch(code -> code.getBatchNo().equals(batchNo));
            }

            @Override
            public boolean saveAll(List<DeviceQrCode> list) {
                saved = list;
                return true;
            }
        };
        var support = new DeviceQrCodeSupportService(manager, null, null, null, null, null, null);
        var service = new DeviceQrCodeAdminService(manager, support, null, null);
        var param = new DeviceQrCodeBatchParam().setProgramType("h5").setAmountType("random").setCount(1);
        for (int length : List.of(54, 64, 65)) {
            assertThrows(BizInfoException.class, () -> service.createBatch(param.setBatchNo("A".repeat(length))));
        }
        assertTrue(manager.saved.isEmpty());
        service.createBatch(param.setBatchNo("A".repeat(53)));
        String code = manager.saved.getFirst().getCode();
        assertEquals(64, code.length());
        assertTrue(code.startsWith(param.getBatchNo() + "001"));
        assertThrows(OperationFailException.class, () -> service.createBatch(param));
    }
}
