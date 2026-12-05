package cn.daxpay.open.channel.douyin.service.payment.complaint;

import cn.daxpay.open.channel.douyin.client.DouyinChannelClient;
import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintCallbackUrlReq;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintCallbackUrlResp;
import cn.daxpay.open.channel.douyin.service.direct.DouyinDirectConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.system.entity.config.platform.infra.PlatformUrlConfig;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 抖音投诉回调地址配置服务单测
///
/// 覆盖平台建议地址拼接(含 backendBaseUrl 尾斜杠归一)、通道侧查询失败的降级与回填请求地址;
/// 通道调用由 Mock 替换, 不触达真实子应用。
@ExtendWith(MockitoExtension.class)
class DouyinComplaintConfigServiceTest {

    @Mock
    private DouyinChannelClient douyinChannelClient;

    @Mock
    private DouyinDirectConfigAssembler douyinDirectConfigAssembler;

    @Mock
    private PlatformUrlConfigService platformUrlConfigService;

    @InjectMocks
    private DouyinComplaintConfigService douyinComplaintConfigService;

    @Test
    @DisplayName("查询: 通道侧不可达时仅返回平台建议地址")
    void queryDegradesWhenChannelUnreachable() {
        when(platformUrlConfigService.getUrlConfig())
                .thenReturn(new PlatformUrlConfig().setBackendBaseUrl("https://api.example.com/"));
        when(douyinDirectConfigAssembler.buildComplaintConfig("M1", "CH1"))
                .thenReturn(new DouyinSdkCredential());
        when(douyinChannelClient.complaintCallbackUrlGet(any()))
                .thenReturn(new DaxResult<>(500, "unreachable"));

        DouyinComplaintCallbackUrlResp resp = douyinComplaintConfigService.query("M1", "CH1");

        assertEquals("https://api.example.com/unipay/callback/M1/CH1/douyin/complaint",
                resp.getSuggestUrl(), "尾斜杠应归一后拼接路径");
        assertNull(resp.getCallbackUrl(), "通道不可达时回调地址留空");
    }

    @Test
    @DisplayName("查询: 平台后端地址未配置时拒绝生成")
    void queryRejectsBlankBackendBaseUrl() {
        when(platformUrlConfigService.getUrlConfig()).thenReturn(new PlatformUrlConfig());

        BizInfoException exception = assertThrows(BizInfoException.class,
                () -> douyinComplaintConfigService.query("M1", "CH1"));

        assertEquals("pay.error.complaint.notifyUrlInvalid", exception.resolveMessageKey());
    }

    @Test
    @DisplayName("回填: 提交平台建议地址并回显抖音侧最新配置")
    void saveUsesSuggestUrl() {
        when(platformUrlConfigService.getUrlConfig())
                .thenReturn(new PlatformUrlConfig().setBackendBaseUrl("https://api.example.com"));
        when(douyinDirectConfigAssembler.buildComplaintConfig("M1", "CH1"))
                .thenReturn(new DouyinSdkCredential());
        when(douyinChannelClient.complaintCallbackUrlSave(any())).thenReturn(new DaxResult<>(0, "ok"));
        OffsetDateTime updatedAt = OffsetDateTime.parse("2026-11-02T10:30:00+08:00");
        when(douyinChannelClient.complaintCallbackUrlGet(any())).thenReturn(new DaxResult<>(0,
                new DouyinComplaintCallbackUrlResp()
                        .setMchId("DY1")
                        .setCallbackUrl("https://api.example.com/unipay/callback/M1/CH1/douyin/complaint")
                        .setUpdatedAt(updatedAt),
                "ok"));

        DouyinComplaintCallbackUrlResp resp = douyinComplaintConfigService.save("M1", "CH1");

        ArgumentCaptor<DouyinComplaintCallbackUrlReq> captor =
                ArgumentCaptor.forClass(DouyinComplaintCallbackUrlReq.class);
        verify(douyinChannelClient).complaintCallbackUrlSave(captor.capture());
        assertEquals("https://api.example.com/unipay/callback/M1/CH1/douyin/complaint",
                captor.getValue().getCallbackUrl(), "回填地址应与建议地址一致");
        assertEquals("DY1", resp.getMchId());
        assertEquals(updatedAt, resp.getUpdatedAt());
    }
}
