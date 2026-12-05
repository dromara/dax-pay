package cn.daxpay.open.channel.douyin.service.payment.complaint;

import cn.daxpay.open.channel.douyin.client.DouyinChannelClient;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintListReq;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintDownloadImageResp;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintItemResp;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintListResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 抖音投诉业务服务单测
///
/// 覆盖列表日期窗换算、条目到领域 BO 的字段映射、单笔回查的空数据处理与图片 Base64 解码;
/// 通道调用由 Mock 替换, 不触达真实子应用。
@ExtendWith(MockitoExtension.class)
class DouyinComplaintServiceTest {

    @Mock
    private DouyinChannelClient douyinChannelClient;

    @InjectMocks
    private DouyinComplaintService douyinComplaintService;

    @Test
    @DisplayName("列表同步: 日期窗按东八区墙钟取日期并映射领域 BO")
    void syncListMapsFields() {
        OffsetDateTime complaintTime = OffsetDateTime.parse("2026-11-02T10:30:00+08:00");
        OffsetDateTime negoTime = OffsetDateTime.parse("2026-11-02T11:00:00+08:00");
        DouyinComplaintItemResp item = new DouyinComplaintItemResp()
                .setChannelComplaintId("C1")
                .setOutTradeNo("T1")
                .setOutOrderNo("O1")
                .setAmount(100L)
                .setComplaintType("退款")
                .setComplaintReason("原因")
                .setComplaintContent("内容")
                .setPayerContact("13800000000")
                .setStatus("processing")
                .setChannelStatus("PROCESSING")
                .setComplaintTime(complaintTime)
                .setImageMediaIds(List.of("M1"))
                .setNegos(List.of(new DouyinComplaintItemResp.NegoItem()
                        .setChannelNegoId("N1")
                        .setDirection("user")
                        .setContent("留言")
                        .setNegoTime(negoTime)));
        DouyinComplaintListResp listResp = new DouyinComplaintListResp()
                .setTotal(1)
                .setItems(List.of(item));
        when(douyinChannelClient.complaintList(any())).thenReturn(new DaxResult<>(0, listResp, "ok"));

        List<ComplaintSyncBo> result = douyinComplaintService.syncList(null,
                OffsetDateTime.parse("2026-11-01T16:00:00Z"),
                OffsetDateTime.parse("2026-11-03T15:59:59Z"));

        ArgumentCaptor<DouyinComplaintListReq> captor = ArgumentCaptor.forClass(DouyinComplaintListReq.class);
        verify(douyinChannelClient).complaintList(captor.capture());
        assertEquals("2026-11-02", captor.getValue().getBeginDate(), "UTC 16:00 属于东八区次日");
        assertEquals("2026-11-03", captor.getValue().getEndDate());

        assertEquals(1, result.size());
        ComplaintSyncBo bo = result.get(0);
        assertEquals("C1", bo.getChannelComplaintId());
        assertEquals("douyin", bo.getPlatform());
        assertEquals("T1", bo.getOutTradeNo());
        assertEquals("O1", bo.getOutOrderNo());
        assertEquals(Long.valueOf(100), bo.getAmount());
        assertEquals("退款", bo.getComplaintType());
        assertEquals("原因", bo.getComplaintReason());
        assertEquals("内容", bo.getComplaintContent());
        assertEquals("13800000000", bo.getPayerContact());
        assertEquals("processing", bo.getStatus());
        assertEquals("PROCESSING", bo.getChannelStatus());
        assertEquals(complaintTime, bo.getComplaintTime());
        assertEquals(List.of("M1"), bo.getImageUrls(), "投诉图片 media_id 落 imageUrls");
        assertEquals(1, bo.getNegos().size());
        assertEquals("N1", bo.getNegos().get(0).getChannelNegoId());
        assertEquals("user", bo.getNegos().get(0).getDirection());
        assertEquals(negoTime, bo.getNegos().get(0).getNegoTime());
        assertNotNull(bo.getRawJson(), "原始报文应留档");
    }

    @Test
    @DisplayName("单笔回查: 通道无数据返回 null, 不视为失败")
    void detailReturnsNullWhenNoData() {
        when(douyinChannelClient.complaintDetail(any())).thenReturn(new DaxResult<>(0, null, "ok"));

        assertNull(douyinComplaintService.detail(null, "C1"));
    }

    @Test
    @DisplayName("单笔回查: 通道调用失败抛异常")
    void detailThrowsOnChannelError() {
        when(douyinChannelClient.complaintDetail(any())).thenReturn(new DaxResult<>(500, "channel error"));

        assertThrows(IllegalStateException.class, () -> douyinComplaintService.detail(null, "C1"));
    }

    @Test
    @DisplayName("回调单笔回查: 通道无数据抛异常, 交由通道重试")
    void fetchOneThrowsWhenNoData() {
        when(douyinChannelClient.complaintDetail(any())).thenReturn(new DaxResult<>(0, null, "ok"));

        assertThrows(IllegalStateException.class, () -> douyinComplaintService.fetchOne(null, "C1"));
    }

    @Test
    @DisplayName("图片下载: Base64 解码为图片字节")
    void downloadImageDecodesBase64() {
        byte[] bytes = "image-bytes".getBytes(StandardCharsets.UTF_8);
        DouyinComplaintDownloadImageResp resp = new DouyinComplaintDownloadImageResp()
                .setFileBase64(Base64.getEncoder().encodeToString(bytes))
                .setContentType("image/jpeg");
        when(douyinChannelClient.complaintDownloadImage(any())).thenReturn(new DaxResult<>(0, resp, "ok"));

        assertArrayEquals(bytes, douyinComplaintService.downloadImage("C1", "M1", null));
    }
}
