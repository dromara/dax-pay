package cn.daxpay.open.payment.merchant.service.wxverify;

import cn.daxpay.open.payment.merchant.dao.wxverify.WxDomainVerifyManager;
import cn.daxpay.open.payment.merchant.entity.wxverify.WxDomainVerify;
import cn.daxpay.open.payment.merchant.param.wxverify.WxDomainVerifyUploadParam;
import cn.daxpay.open.payment.merchant.result.wxverify.WxDomainVerifyResult;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.core.exception.operation.OperationFailException;
import cn.daxpay.open.platform.iam.service.client.ClientCodeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 域名校验文件服务单测
///
/// 覆盖撞码提示按归属分层:
/// - 同归属重复上传保持「请勿重复上传」原提示;
/// - 跨商户撞码时运营端回显归属商户, 商户端仅提示已被其他商户占用;
/// - 撞码对象为平台级记录时提示已被平台级占用;
/// - 无撞码正常落库。
@ExtendWith(MockitoExtension.class)
class WxDomainVerifyServiceTest {

    private static final String VERIFY_CODE = "PjhdRxpB8FhG06Fr";
    private static final String FILE_NAME = "MP_verify_" + VERIFY_CODE + ".txt";

    @Mock
    private WxDomainVerifyManager wxDomainVerifyManager;

    @Mock
    private TransService transService;

    @Mock
    private ClientCodeService clientCodeService;

    private WxDomainVerifyService service;

    @BeforeEach
    void setUp() {
        service = new WxDomainVerifyService(wxDomainVerifyManager, transService, clientCodeService);
    }

    @Test
    @DisplayName("同商户重复上传: 保持原重复提示, 不落库")
    void uploadSameMchDuplicateShouldKeepOriginalMessage() {
        when(wxDomainVerifyManager.findByVerifyCodeNotTenant(VERIFY_CODE))
                .thenReturn(Optional.of(this.owner(false, "M100")));

        OperationFailException ex = assertThrows(OperationFailException.class,
                () -> service.upload(this.param(), "M100"));

        assertEquals("error.payment.merchant.wxVerifyCodeDuplicate", ex.resolveMessageKey());
        verify(wxDomainVerifyManager, never()).save(any(WxDomainVerify.class));
    }

    @Test
    @DisplayName("运营端跨商户撞码: 回显归属商户编号, 不落库")
    void uploadCrossMchShouldExposeOwnerToAdmin() {
        when(wxDomainVerifyManager.findByVerifyCodeNotTenant(VERIFY_CODE))
                .thenReturn(Optional.of(this.owner(false, "M200")));
        when(clientCodeService.getClientCode()).thenReturn(ClientEnum.ADMIN.getCode());

        OperationFailException ex = assertThrows(OperationFailException.class,
                () -> service.upload(this.param(), "M100"));

        assertEquals("error.payment.merchant.wxVerifyCodeOccupiedByMch", ex.resolveMessageKey());
        assertArrayEquals(new Object[]{"M200"}, ex.getArgs());
        verify(transService).translate(any(WxDomainVerifyResult.class));
        verify(wxDomainVerifyManager, never()).save(any(WxDomainVerify.class));
    }

    @Test
    @DisplayName("商户端跨商户撞码: 不暴露归属商户, 不查翻译")
    void uploadCrossMchShouldNotExposeOwnerToMerchant() {
        when(wxDomainVerifyManager.findByVerifyCodeNotTenant(VERIFY_CODE))
                .thenReturn(Optional.of(this.owner(false, "M200")));
        when(clientCodeService.getClientCode()).thenReturn(ClientEnum.MERCHANT.getCode());

        OperationFailException ex = assertThrows(OperationFailException.class,
                () -> service.upload(this.param(), "M100"));

        assertEquals("error.payment.merchant.wxVerifyCodeOccupiedByOtherMch", ex.resolveMessageKey());
        verify(transService, never()).translate(any(Object.class));
        verify(wxDomainVerifyManager, never()).save(any(WxDomainVerify.class));
    }

    @Test
    @DisplayName("撞码对象为平台级记录: 提示已被平台级占用")
    void uploadOverPlatformRecordShouldReportPlatformOccupied() {
        when(wxDomainVerifyManager.findByVerifyCodeNotTenant(VERIFY_CODE))
                .thenReturn(Optional.of(this.owner(true, "0")));

        OperationFailException ex = assertThrows(OperationFailException.class,
                () -> service.upload(this.param(), "M100"));

        assertEquals("error.payment.merchant.wxVerifyCodePlatformOccupied", ex.resolveMessageKey());
        verify(wxDomainVerifyManager, never()).save(any(WxDomainVerify.class));
    }

    @Test
    @DisplayName("无撞码: 正常落库并返回结果")
    void uploadWithoutDuplicateShouldSave() {
        when(wxDomainVerifyManager.findByVerifyCodeNotTenant(VERIFY_CODE)).thenReturn(Optional.empty());

        WxDomainVerifyResult result = service.upload(this.param(), "M100");

        assertEquals(FILE_NAME, result.getFileName());
        assertEquals(VERIFY_CODE, result.getVerifyCode());
        verify(wxDomainVerifyManager).save(any(WxDomainVerify.class));
    }

    private WxDomainVerifyUploadParam param() {
        return new WxDomainVerifyUploadParam()
                .setFileName(FILE_NAME)
                .setFileContent(VERIFY_CODE);
    }

    private WxDomainVerify owner(boolean platform, String mchNo) {
        WxDomainVerify owner = new WxDomainVerify()
                .setFileName(FILE_NAME)
                .setVerifyCode(VERIFY_CODE)
                .setPlatform(platform);
        owner.setMchNo(mchNo);
        return owner;
    }
}
