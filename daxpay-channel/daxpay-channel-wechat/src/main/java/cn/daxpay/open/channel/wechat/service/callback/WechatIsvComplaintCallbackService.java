package cn.daxpay.open.channel.wechat.service.callback;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatCallbackParseReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintDetailReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintCallbackParseResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintItemResp;
import cn.daxpay.open.channel.wechat.code.WechatCode;
import cn.daxpay.open.channel.wechat.dao.isv.WechatIsvChannelMerchantManager;
import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvChannelMerchant;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvConfigAssembler;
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
import java.util.Optional;

/// # 微信投诉通知回调处理服务(服务商)
///
/// 服务商回调地址是服务商级(一个地址收全部子商户推送), 回调体只有投诉单号+动作类型,
/// 也没有子商户号。处理链: 验签解密 → 按 complaint_id 查详情拿被诉商户号 complained_mchid →
/// 反查特约商户绑定定位 DaxPay 商户/通道商户 → 建 CALLBACK 任务定向同步;
/// 反查不到时退化为服务商全量同步, 保证不丢事件。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatIsvComplaintCallbackService {

    /// 支付通道
    private static final String CHANNEL = "wechat";

    /// 投诉平台
    private static final String PLATFORM = "wechat";

    /// 服务商产品编码
    private static final String ISV_PRODUCT = "wechat_isv";

    /// 未反查到子商户时的平台哨兵商户号
    private static final String PLATFORM_MCH_NO = "0";

    /// 通知号去重键前缀
    private static final String DEDUPE_KEY_PREFIX = "complaint:callback:wechat:isv:";

    /// error_msg 列长度上限
    private static final int ERROR_MSG_MAX_LENGTH = 500;

    /// 原始报文落库长度上限
    private static final int RAW_BODY_MAX_LENGTH = 20000;

    /// 回调任务操作人标识
    private static final String CALLBACK_OPERATOR = "wechat-isv-callback";

    private final PlatformConfigProperties platformConfigProperties;
    private final WechatIsvConfigAssembler isvConfigAssembler;
    private final WechatChannelClient wechatChannelClient;
    private final WechatIsvChannelMerchantManager isvChannelMerchantManager;
    private final ComplaintSyncService complaintSyncService;
    private final PayComplaintNotifyConfigManager notifyConfigManager;
    private final PayComplaintNotifyRecordManager notifyRecordManager;
    private final StringRedisTemplate stringRedisTemplate;

    /// 处理服务商微信投诉回调
    public ComplaintCallbackHandleResult complaintHandle(HttpServletRequest request) {
        String body = JakartaServletUtil.getBody(request);
        Map<String, String> headerMap = JakartaServletUtil.getHeaderMap(request);
        WechatComplaintCallbackParseResp parseResp = null;
        try {
            // 1. 服务商级凭证(不绑定特约商户)
            WechatSdkCredential credential = isvConfigAssembler.buildIsvComplaintCallbackConfig();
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
                this.saveRecord(PLATFORM_MCH_NO, null, body, parseResp,
                        ComplaintSyncRecordStatusEnum.FAILED.getCode(), null, failMsg);
                return ComplaintCallbackHandleResult.fail(failMsg);
            }
            // 3. 服务商级开关关闭或配置缺失时只记录不处理; 微信侧可能仍保留旧注册地址,
            //    以本地配置为准, 不依赖通道注销是否成功
            boolean isvEnabled = notifyConfigManager
                    .findIsv(PLATFORM_MCH_NO, CHANNEL, PLATFORM, ISV_PRODUCT)
                    .map(config -> Boolean.TRUE.equals(config.getEnabled()))
                    .orElse(false);
            if (!isvEnabled) {
                this.saveRecord(PLATFORM_MCH_NO, null, body, parseResp,
                        ComplaintSyncRecordStatusEnum.SKIPPED.getCode(), null, "isv callback disabled");
                return ComplaintCallbackHandleResult.ok();
            }
            // 4. 通知号去重
            if (StrUtil.isNotBlank(parseResp.getNotifyId())) {
                Boolean first = stringRedisTemplate.opsForValue()
                        .setIfAbsent(DEDUPE_KEY_PREFIX + parseResp.getNotifyId(), "1",
                                platformConfigProperties.getComplaintCallbackDedupeTtl());
                if (Boolean.FALSE.equals(first)) {
                    this.saveRecord(PLATFORM_MCH_NO, null, body, parseResp,
                            ComplaintSyncRecordStatusEnum.SKIPPED.getCode(), null, "duplicate notify");
                    return ComplaintCallbackHandleResult.ok();
                }
            }
            // 5. 按 complaint_id 查详情拿被诉商户号, 反查特约商户绑定
            String subMchId = this.queryComplainedMchid(credential, parseResp.getComplaintId());
            Optional<WechatIsvChannelMerchant> binding = StrUtil.isBlank(subMchId)
                    ? Optional.empty()
                    : isvChannelMerchantManager.findBySubMchIdNotTenant(subMchId);
            ComplaintSyncParam param = new ComplaintSyncParam().setChannel(CHANNEL);
            String recordMchNo = PLATFORM_MCH_NO;
            String recordChannelMchNo = null;
            // 匹配到子商户时带投诉单号走单笔回查; 反查不到时留空, 走窗口全量兜底
            String singleComplaintId = null;
            if (binding.isPresent()) {
                WechatIsvChannelMerchant merchant = binding.get();
                recordMchNo = merchant.getMchNo();
                recordChannelMchNo = merchant.getChannelMchNo();
                param.setMchNo(recordMchNo)
                        .setChannelMchNo(recordChannelMchNo)
                        .setProduct(merchant.getProduct());
                singleComplaintId = parseResp.getComplaintId();
            } else {
                // 反查不到: 退化为服务商全量同步(所有子商户), 事件不丢
                log.warn("服务商投诉回调未匹配到特约商户, 退化为全量同步: complaintId={}, subMchId={}",
                        parseResp.getComplaintId(), subMchId);
                param.setProduct(ISV_PRODUCT);
            }
            Long taskId = complaintSyncService.createCallbackTask(param, CALLBACK_OPERATOR, singleComplaintId);
            complaintSyncService.executeAsync(taskId);
            this.saveRecord(recordMchNo, recordChannelMchNo, body, parseResp,
                    ComplaintSyncRecordStatusEnum.SUCCESS.getCode(), taskId, null);
            log.info("服务商投诉回调已受理: complaintId={}, subMchId={}, mchNo={}, channelMchNo={}, taskId={}",
                    parseResp.getComplaintId(), subMchId, recordMchNo, recordChannelMchNo, taskId);
            return ComplaintCallbackHandleResult.ok();
        } catch (Exception e) {
            String errorMsg = this.rootMsg(e);
            log.error("服务商投诉回调处理失败: error={}", errorMsg, e);
            // 处理失败释放去重键, 让微信重试可以重新处理同一通知
            this.clearDedupe(parseResp);
            this.saveRecord(PLATFORM_MCH_NO, null, body, parseResp,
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

    /// 按 complaint_id 查详情, 返回被诉商户号(complained_mchid); 查不到返回 null
    private String queryComplainedMchid(WechatSdkCredential credential, String complaintId) {
        if (StrUtil.isBlank(complaintId)) {
            return null;
        }
        WechatComplaintDetailReq detailReq = new WechatComplaintDetailReq();
        detailReq.setCredential(credential);
        detailReq.setComplaintId(complaintId);
        DaxResult<WechatComplaintItemResp> result = wechatChannelClient.complaintDetail(detailReq);
        if (Objects.isNull(result) || result.getCode() != 0 || Objects.isNull(result.getData())) {
            throw new IllegalStateException("complaint detail query failed: "
                    + (Objects.isNull(result) ? "channel response empty" : result.getMsg()));
        }
        return result.getData().getComplainedMchid();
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
            record.setProduct(ISV_PRODUCT);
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
            log.error("服务商投诉回调台账落库失败: mchNo={}", mchNo, e);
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
