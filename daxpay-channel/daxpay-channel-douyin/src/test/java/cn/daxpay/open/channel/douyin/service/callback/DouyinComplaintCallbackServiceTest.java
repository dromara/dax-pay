package cn.daxpay.open.channel.douyin.service.callback;

import cn.daxpay.open.channel.douyin.client.DouyinChannelClient;
import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintCallbackParseResp;
import cn.daxpay.open.channel.douyin.code.DouyinPayCode;
import cn.daxpay.open.channel.douyin.service.direct.DouyinDirectConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 抖音投诉回调服务单测
///
/// 覆盖回调验签结果分支与快照刷新结果: 验签失败/通道无数据/刷新成功分别对应失败或成功应答,
/// 失败时应答失败交由抖音重试; 验签未通过不触达落库链路。
@ExtendWith(MockitoExtension.class)
class DouyinComplaintCallbackServiceTest {

    @Mock
    private DouyinChannelClient douyinChannelClient;

    @Mock
    private DouyinDirectConfigAssembler douyinDirectConfigAssembler;

    @Mock
    private ComplaintService complaintService;

    @Mock
    private ChannelMerchantManager channelMerchantManager;

    @InjectMocks
    private DouyinComplaintCallbackService douyinComplaintCallbackService;

    @Test
    @DisplayName("回调处理: 验签失败应答失败且不触达落库")
    void unverifiedReturnsFail() throws IOException {
        when(douyinDirectConfigAssembler.buildComplaintConfig("M1", "CH1"))
                .thenReturn(new DouyinSdkCredential());
        when(douyinChannelClient.parseComplaintCallback(any())).thenReturn(new DaxResult<>(0,
                new DouyinComplaintCallbackParseResp().setVerified(false), "ok"));

        String result = douyinComplaintCallbackService.complaintHandle("M1", "CH1", request("{}"));

        assertEquals(DouyinPayCode.NOTIFY_FAIL, result);
        verify(complaintService, never()).syncOne(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("回调处理: 通道商户不存在应答失败")
    void merchantMissingReturnsFail() throws IOException {
        when(douyinDirectConfigAssembler.buildComplaintConfig("M1", "CH1"))
                .thenReturn(new DouyinSdkCredential());
        when(douyinChannelClient.parseComplaintCallback(any())).thenReturn(new DaxResult<>(0,
                verifiedResp("C1"), "ok"));
        when(channelMerchantManager.findByChannelMchNo("CH1")).thenReturn(Optional.empty());

        assertEquals(DouyinPayCode.NOTIFY_FAIL,
                douyinComplaintCallbackService.complaintHandle("M1", "CH1", request("{}")));
    }

    @Test
    @DisplayName("回调处理: 验签通过且单笔同步落库成功应答成功")
    void refreshedReturnsSuccess() throws IOException {
        DouyinSdkCredential credential = new DouyinSdkCredential();
        ChannelMerchant merchant = new ChannelMerchant();
        merchant.setProduct("douyin_pay");
        when(douyinDirectConfigAssembler.buildComplaintConfig("M1", "CH1")).thenReturn(credential);
        when(douyinChannelClient.parseComplaintCallback(any())).thenReturn(new DaxResult<>(0,
                verifiedResp("C1"), "ok"));
        when(channelMerchantManager.findByChannelMchNo("CH1")).thenReturn(Optional.of(merchant));
        when(complaintService.syncOne("M1", "CH1", "douyin_pay", "douyin", "douyin", "C1"))
                .thenReturn(true);

        assertEquals(DouyinPayCode.NOTIFY_SUCCESS,
                douyinComplaintCallbackService.complaintHandle("M1", "CH1", request("{}")));
    }

    @Test
    @DisplayName("回调处理: 通道侧投诉单不存在应答失败")
    void notSavedReturnsFail() throws IOException {
        DouyinSdkCredential credential = new DouyinSdkCredential();
        ChannelMerchant merchant = new ChannelMerchant();
        merchant.setProduct("douyin_pay");
        when(douyinDirectConfigAssembler.buildComplaintConfig("M1", "CH1")).thenReturn(credential);
        when(douyinChannelClient.parseComplaintCallback(any())).thenReturn(new DaxResult<>(0,
                verifiedResp("C1"), "ok"));
        when(channelMerchantManager.findByChannelMchNo("CH1")).thenReturn(Optional.of(merchant));
        when(complaintService.syncOne("M1", "CH1", "douyin_pay", "douyin", "douyin", "C1"))
                .thenReturn(false);

        assertEquals(DouyinPayCode.NOTIFY_FAIL,
                douyinComplaintCallbackService.complaintHandle("M1", "CH1", request("{}")));
    }

    /// 构造验签通过的解析结果
    private DouyinComplaintCallbackParseResp verifiedResp(String complaintId) {
        return new DouyinComplaintCallbackParseResp()
                .setVerified(true)
                .setComplaintId(complaintId);
    }

    /// 构造携带固定报文的回调请求(无业务 header)
    private HttpServletRequest request(String body) throws IOException {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader(body)));
        when(request.getHeaderNames()).thenReturn(Collections.emptyEnumeration());
        return request;
    }
}
