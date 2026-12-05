package cn.daxpay.open.channel.douyin.service.callback;

import cn.daxpay.open.channel.douyin.client.DouyinChannelClient;
import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.client.req.DouyinCallbackParseReq;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintCallbackParseResp;
import cn.daxpay.open.channel.douyin.code.DouyinPayCode;
import cn.daxpay.open.channel.douyin.service.direct.DouyinDirectConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintService;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/// # 抖音投诉回调处理服务
///
/// 抖音投诉异步通知 → 主应用接收原始 header + body → 按 channelMchNo 组装投诉凭证 →
/// 转发到子应用(channel-one)验签解析 → 反查通道商户 → 按投诉单号回查单条投诉刷新本地快照。
///
/// 投诉凭证为商户维度(不解析应用); 落库幂等由 `(channel, platform, channel_complaint_id)` 唯一索引兜底,
/// 本类不自行查重; 任一步失败返回失败应答, 交由抖音重试。
@Slf4j
@Service
@RequiredArgsConstructor
public class DouyinComplaintCallbackService {

    private final DouyinChannelClient douyinChannelClient;
    private final DouyinDirectConfigAssembler douyinDirectConfigAssembler;
    private final ComplaintService complaintService;
    private final ChannelMerchantManager channelMerchantManager;

    /// 投诉回调处理
    public String complaintHandle(String mchNo, String channelMchNo, HttpServletRequest request) {
        // 1. 提取回调原始数据
        String body = JakartaServletUtil.getBody(request);
        Map<String, String> headerMap = JakartaServletUtil.getHeaderMap(request);

        // 2. 组装凭证(投诉为商户维度, 不解析应用)
        DouyinSdkCredential credential = douyinDirectConfigAssembler.buildComplaintConfig(mchNo, channelMchNo);

        // 3. 转发到子应用验签解析
        DouyinComplaintCallbackParseResp resp;
        try {
            resp = this.parseComplaintCallback(credential, body, headerMap);
        } catch (Exception e) {
            log.error("抖音投诉回调验签通道调用异常: channelMchNo={}", channelMchNo, e);
            return DouyinPayCode.NOTIFY_FAIL;
        }
        if (resp == null || !resp.isVerified() || StrUtil.isBlank(resp.getComplaintId())) {
            log.error("抖音投诉回调验签失败: channelMchNo={}", channelMchNo);
            return DouyinPayCode.NOTIFY_FAIL;
        }

        // 4. 按投诉单号回查并刷新快照(复用单笔同步链路, 幂等靠唯一索引)
        try {
            ChannelMerchant merchant = channelMerchantManager.findByChannelMchNo(channelMchNo)
                    .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
            boolean saved = complaintService.syncOne(mchNo, channelMchNo, merchant.getProduct(),
                    ChannelEnum.DOUYIN.getCode(), ComplaintPlatformEnum.DOUYIN.getCode(),
                    resp.getComplaintId());
            if (!saved) {
                // 通道侧投诉单不存在/已删除, 应答失败交由抖音重试
                log.error("抖音投诉回调刷新失败, 通道侧无数据: channelMchNo={}, complaintId={}",
                        channelMchNo, resp.getComplaintId());
                return DouyinPayCode.NOTIFY_FAIL;
            }
        } catch (Exception e) {
            // 回查或落库失败返回失败应答, 让抖音重试
            log.error("抖音投诉回调落库失败: channelMchNo={}, complaintId={}",
                    channelMchNo, resp.getComplaintId(), e);
            return DouyinPayCode.NOTIFY_FAIL;
        }
        return DouyinPayCode.NOTIFY_SUCCESS;
    }

    /// 转发到子应用验签解析
    private DouyinComplaintCallbackParseResp parseComplaintCallback(DouyinSdkCredential credential,
                                                                   String body, Map<String, String> headerMap) {
        DouyinCallbackParseReq req = new DouyinCallbackParseReq();
        req.setCredential(credential);
        req.setBody(body);
        req.setSerial(this.getHeader(headerMap, DouyinPayCode.HEADER_SERIAL));
        req.setNonce(this.getHeader(headerMap, DouyinPayCode.HEADER_NONCE));
        req.setSignature(this.getHeader(headerMap, DouyinPayCode.HEADER_SIGNATURE));
        req.setTimestamp(this.getHeader(headerMap, DouyinPayCode.HEADER_TIMESTAMP));
        DaxResult<DouyinComplaintCallbackParseResp> result = douyinChannelClient.parseComplaintCallback(req);
        if (result.getCode() != 0) {
            log.error("抖音投诉回调验签通道调用失败: {}", result.getMsg());
            return null;
        }
        return result.getData();
    }

    /// 获取 header(大小写兼容)
    private String getHeader(Map<String, String> headerMap, String name) {
        String value = headerMap.get(name);
        return value != null ? value : headerMap.get(name.toLowerCase());
    }
}
