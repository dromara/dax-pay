package cn.daxpay.open.platform.capability.file.service;

import cn.daxpay.open.platform.capability.file.entity.PlatformFileRecord;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class PlatformFileServiceAccessTest {
    @Test
    void compareSignedMetadata() {
        var record = new PlatformFileRecord().setSize(50L).setContentType("image/png");
        PlatformFileService.verifyMetadata(record, 50L, "image/png; charset=UTF-8");
        Assertions.assertThrows(cn.daxpay.open.platform.core.exception.BizInfoException.class,
                () -> PlatformFileService.verifyMetadata(record, 42L, "image/png"));
        Assertions.assertThrows(cn.daxpay.open.platform.core.exception.BizInfoException.class,
                () -> PlatformFileService.verifyMetadata(record, 50L, "text/html"));
    }

    @Test
    void onlyPublicAllowsAnonymous() {
        var record = new PlatformFileRecord().setAccessType("public");
        PlatformFileService.checkRead(record, null, false);
        record.setAccessType("private");
        Assertions.assertThrows(DataNotExistException.class, () -> PlatformFileService.checkRead(record, null, false));
        Assertions.assertThrows(DataNotExistException.class, () -> PlatformFileService.checkRead(record, 1L, false));
        PlatformFileService.checkRead(record, null, true);
    }

    @Test
    void requireSameUploaderForConfirmationAndPrivateAccess() {
        var record = new PlatformFileRecord().setAccessType("private");
        record.setCreator(1L);
        PlatformFileService.requireUploader(record, 1L);
        PlatformFileService.checkRead(record, 1L, false);
        Assertions.assertThrows(DataNotExistException.class, () -> PlatformFileService.requireUploader(record, 2L));
        Assertions.assertThrows(DataNotExistException.class, () -> PlatformFileService.checkRead(record, 2L, false));
    }
}
