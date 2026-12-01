package cn.daxpay.open.channel.wechat.service.callback;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatCallbackParseReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintCallbackParseResp;
import cn.daxpay.open.channel.wechat.code.WechatCode;
import cn.daxpay.open.channel.wechat.service.direct.WechatDirectConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNotifyConfigManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNotifyRecordManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNotifyRecord;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncRecordStatusEnum;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintSyncParam;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintSyncService;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;

/// # 微信投诉通知回调处理服务(直连)
///
/// 微信投诉回调是"薄通知"(仅投诉单号 + 动作类型): 验签解密后按通知号去重,
/// 建一条 CALLBACK 触发任务异步执行窗口同步, 数据仍由查询接口拉取并幂等落库。
/// 5 秒应答窗口内不做通道拉取; 每次回调(含失败/重复)都落 `pay_complaint_notify_record` 台账。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatComplaintCallbackService {

    /// 支付通道
    private static final String CHANNEL = "wechat";

    /// 投诉平台
    private static final String PLATFORM = "wechat";

    /// 通知号去重键前缀
    private static final String DEDUPE_KEY_PREFIX = "complaint:callback:wechat:";

    /// error_msg 列长度上限
    private static final int ERROR_MSG_MAX_LENGTH = 500;

    /// 原始报文落库长度上限
    private static final int RAW_BODY_MAX_LENGTH = 20000;

    /// 回调任务操作人标识
    private static final String CALLBACK_OPERATOR = "wechat-callback";

    private final PlatformConfigProperties platformConfigProperties;
    private final WechatDirectConfigAssembler directConfigAssembler;
    private final WechatChannelClient wechatChannelClient;
    private final ComplaintSyncService complaintSyncService;
    private final PayComplaintNotifyConfigManager notifyConfigManager;
    private final PayComplaintNotifyRecordManager notifyRecordManager;
    private final StringRedisTemplate stringRedisTemplate;

    /// 处理直连微信投诉回调
    public ComplaintCallbackHandleResult complaintHandle(String mchNo, String channelMchNo,
                                                         HttpServletRequest request) {
        String body = JakartaServletUtil.getBody(request);
        Map<String, String> headerMap = JakartaServletUtil.getHeaderMap(request);
        WechatComplaintCallbackParseResp parseResp = null;
        try {
            // 1. 组装投诉专用凭证(不解析应用)
            WechatSdkCredential credential = directConfigAssembler.buildComplaintConfig(mchNo, channelMchNo);
            // 2. 转发子应用验签 + 解密
            WechatCallbackParseReq parseReq = new WechatCallbackParseReq();
            parseReq.setCredential(credential);
            parseReq.setBody(body);
            parseReq.setSerial(this.getHeader(headerMap, WechatCode.HEADER_SERIAL));
            parseReq.setNonce(this.getHeader(headerMap, WechatCode.HEADER_NONCE));
            parseReq.setSignature(this.getHeader(headerMap, WechatCode.HEADER_SIGNATURE));
            parseReq.setTimestamp(this.getHeader(headerMap, WechatCode.HEADER_TIMESTAMP));
            DaxResult<WechatComplaintCallbackParseResp> result =
                    wechatChannelClient.parseComplaintCallback(parseReq);
            parseResp = Objects.isNull(result) ? null : result.getData();
            if (Objects.isNull(result) || result.getCode() != 0
                    || Objects.isNull(parseResp) || !parseResp.isVerified()) {
                String failMsg = this.failMessage(result, parseResp);
                this.saveRecord(mchNo, channelMchNo, body, parseResp,
                        ComplaintSyncRecordStatusEnum.FAILED.getCode(), null, failMsg);
                return ComplaintCallbackHandleResult.fail(failMsg);
            }
            // 3. 商户级开关关闭或配置缺失时只记录不处理(正常应答, 避免微信持续重试);
            //    微信侧可能仍保留旧注册地址, 以本地配置为准, 不依赖通道注销是否成功
            boolean merchantEnabled = notifyConfigManager
                    .findDirect(mchNo, CHANNEL, PLATFORM, channelMchNo)
                    .map(config -> Boolean.TRUE.equals(config.getEnabled()))
                    .orElse(false);
            if (!merchantEnabled) {
                this.saveRecord(mchNo, channelMchNo, body, parseResp,
                        ComplaintSyncRecordStatusEnum.SKIPPED.getCode(), null, "merchant callback disabled");
                return ComplaintCallbackHandleResult.ok();
            }
            // 4. 通知号去重(微信失败重试 2 小时内同一通知号会重复投递)
            if (StrUtil.isNotBlank(parseResp.getNotifyId())) {
                Boolean first = stringRedisTemplate.opsForValue()
                        .setIfAbsent(DEDUPE_KEY_PREFIX + parseResp.getNotifyId(), "1",
                                platformConfigProperties.getComplaintCallbackDedupeTtl());
                if (Boolean.FALSE.equals(first)) {
                    this.saveRecord(mchNo, channelMchNo, body, parseResp,
                            ComplaintSyncRecordStatusEnum.SKIPPED.getCode(), null, "duplicate notify");
                    return ComplaintCallbackHandleResult.ok();
                }
            }
            // 5. 建回调任务并异步执行: 5 秒应答窗口内不拉取通道数据; 带投诉单号走单笔回查
            ComplaintSyncParam param = new ComplaintSyncParam()
                    .setMchNo(mchNo)
                    .setChannelMchNo(channelMchNo)
                    .setChannel(CHANNEL);
            Long taskId = complaintSyncService.createCallbackTask(
                    param, CALLBACK_OPERATOR, parseResp.getComplaintId());
            complaintSyncService.executeAsync(taskId);
            this.saveRecord(mchNo, channelMchNo, body, parseResp,
                    ComplaintSyncRecordStatusEnum.SUCCESS.getCode(), taskId, null);
            log.info("微信投诉回调已受理: mchNo={}, channelMchNo={}, complaintId={}, actionType={}, taskId={}",
                    mchNo, channelMchNo, parseResp.getComplaintId(), parseResp.getActionType(), taskId);
            return ComplaintCallbackHandleResult.ok();
        } catch (Exception e) {
            String errorMsg = this.rootMsg(e);
            log.error("微信投诉回调处理失败: mchNo={}, channelMchNo={}, error={}",
                    mchNo, channelMchNo, errorMsg, e);
            // 处理失败释放去重键, 让微信重试可以重新处理同一通知
            this.clearDedupe(parseResp);
            this.saveRecord(mchNo, channelMchNo, body, parseResp,
                    ComplaintSyncRecordStatusEnum.FAILED.getCode(), null, errorMsg);
            return ComplaintCallbackHandleResult.fail(errorMsg);
        }
    }

    /// 释放通知号去重键(仅处理失败时调用)
    private void clearDedupe(WechatComplaintCallbackParseResp parseResp) {
        if (Objects.nonNull(parseResp) && StrUtil.isNotBlank(parseResp.getNotifyId())) {
            stringRedisTemplate.delete(DEDUPE_KEY_PREFIX + parseResp.getNotifyId());
        }
    }

    /// 落回调台账(失败不阻断主流程)
    private void saveRecord(String mchNo, String channelMchNo, String body,
                            WechatComplaintCallbackParseResp parseResp, String status,
                            Long taskId, String errorMsg) {
        try {
            PayComplaintNotifyRecord record = new PayComplaintNotifyRecord();
            record.setMchNo(mchNo);
            record.setChannel(CHANNEL);
            record.setPlatform(PLATFORM);
            // 直连: 渠道商户号来自回调 URL
            record.setChannelMchNo(channelMchNo);
            if (Objects.nonNull(parseResp)) {
                record.setNotifyId(parseResp.getNotifyId())
                        .setEventType(parseResp.getEventType())
                        .setActionType(parseResp.getActionType())
                        .setChannelComplaintId(parseResp.getComplaintId());
            }
            record.setStatus(status)
                    .setTaskId(taskId)
                    .setErrorMsg(this.truncate(errorMsg, ERROR_MSG_MAX_LENGTH))
                    .setRawBody(this.truncate(body, RAW_BODY_MAX_LENGTH));
            notifyRecordManager.save(record);
        } catch (Exception e) {
            log.error("投诉回调台账落库失败: mchNo={}, channelMchNo={}", mchNo, channelMchNo, e);
        }
    }

    /// 失败原因: 优先子应用回传的 failMsg, 其次外层结果消息
    private String failMessage(DaxResult<WechatComplaintCallbackParseResp> result,
                               WechatComplaintCallbackParseResp parseResp) {
        if (Objects.nonNull(parseResp) && StrUtil.isNotBlank(parseResp.getFailMsg())) {
            return parseResp.getFailMsg();
        }
        if (Objects.nonNull(result) && StrUtil.isNotBlank(result.getMsg())) {
            return result.getMsg();
        }
        return "complaint callback parse failed";
    }

    /// 取请求头(缺失返回 null)
    private String getHeader(Map<String, String> headerMap, String name) {
        return headerMap.entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    /// 取最内层非空异常消息
    private String rootMsg(Throwable e) {
        String msg = null;
        Throwable current = e;
        while (Objects.nonNull(current)) {
            if (StrUtil.isNotBlank(current.getMessage())) {
                msg = current.getMessage();
            }
            if (Objects.equals(current.getCause(), current)) {
                break;
            }
            current = current.getCause();
        }
        return StrUtil.isBlank(msg) ? e.getClass().getSimpleName() : msg;
    }

    /// 截断(空白归一为 null)
    private String truncate(String text, int maxLength) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }
}
