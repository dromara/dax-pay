package cn.daxpay.open.channel.wechat.service.complaint;

import cn.daxpay.open.channel.wechat.client.req.WechatComplaintNotifyUrlQueryReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintNotifyUrlReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintNotifyUrlResp;
import cn.daxpay.open.channel.wechat.param.complaint.WechatComplaintNotifyToggleParam;
import cn.daxpay.open.channel.wechat.result.complaint.WechatComplaintNotifyConfigResult;
import cn.daxpay.open.channel.wechat.result.direct.WechatDirectChannelMerchantResult;
import cn.daxpay.open.channel.wechat.service.direct.WechatDirectChannelMerchantService;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNotifyConfigManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNotifyConfig;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncRecordStatusEnum;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Objects;

/// # 微信直连投诉回调配置服务
///
/// 管理"是否向微信注册投诉通知地址"的商户级开关: 开启时校验平台后端地址并调用
/// complaint-notifications 注册, 关闭时注销; 注册结果(地址/状态/失败原因)镜像到本地配置表。
/// 一个微信商户号只能有一个投诉回调地址, 开启会覆盖该商户号在平台外配置的地址。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatComplaintNotifyConfigService {

    /// 支付通道
    private static final String CHANNEL = "wechat";

    /// 投诉平台
    private static final String PLATFORM = "wechat";

    /// 回调路径模板
    private static final String CALLBACK_PATH = "/unipay/callback/%s/%s/wechat/complaint";

    /// 注册失败原因列长度上限
    private static final int ERROR_MSG_MAX_LENGTH = 500;

    private final PlatformConfigProperties platformConfigProperties;
    private final PlatformUrlConfigService platformUrlConfigService;
    private final PayComplaintNotifyConfigManager notifyConfigManager;
    private final WechatDirectChannelMerchantService directChannelMerchantService;
    private final WechatComplaintNotifyClientFacade notifyClientFacade;

    /// 查询配置(平台侧开关 + 通道侧实际注册地址)
    public WechatComplaintNotifyConfigResult get(String channelMchNo) {
        WechatDirectChannelMerchantResult merchant = directChannelMerchantService.findByChannelMchNo(channelMchNo);
        PayComplaintNotifyConfig config = notifyConfigManager
                .findDirect(merchant.getMchNo(), CHANNEL, PLATFORM, channelMchNo)
                .orElse(null);
        String backendBaseUrl = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        WechatComplaintNotifyConfigResult result = new WechatComplaintNotifyConfigResult()
                .setMchNo(merchant.getMchNo())
                .setChannelMchNo(channelMchNo)
                .setProduct(merchant.getProduct())
                .setGlobalEnabled(platformConfigProperties.isComplaintCallbackEnabled())
                .setEnabled(Objects.nonNull(config) && Boolean.TRUE.equals(config.getEnabled()))
                .setNotifyUrl(Objects.isNull(config) ? null : config.getNotifyUrl())
                .setRegisterStatus(Objects.isNull(config) ? null : config.getRegisterStatus())
                .setLastRegisterTime(Objects.isNull(config) ? null : config.getLastRegisterTime())
                .setLastError(Objects.isNull(config) ? null : config.getLastError())
                .setBackendBaseUrl(backendBaseUrl)
                .setHttpsReady(this.isHttpsReady(backendBaseUrl));
        // 通道侧地址查询失败不阻断页面展示, 仅回填空
        try {
            result.setChannelRegisteredUrl(this.queryChannelUrl(merchant));
        } catch (Exception e) {
            log.warn("微信投诉回调地址查询失败: channelMchNo={}, error={}", channelMchNo, e.getMessage());
        }
        return result;
    }

    /// 切换开关: 开启时注册回调地址, 关闭时注销
    public void toggle(WechatComplaintNotifyToggleParam param) {
        if (!platformConfigProperties.isComplaintCallbackEnabled()) {
            // 投诉回调功能未开启
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.callbackDisabled");
        }
        WechatDirectChannelMerchantResult merchant =
                directChannelMerchantService.findByChannelMchNo(param.getChannelMchNo());
        if (Boolean.TRUE.equals(param.getEnabled())) {
            this.enable(merchant);
        } else {
            this.disable(merchant);
        }
    }

    /// 开启: 校验 HTTPS → 注册(地址不同则先删后加) → 落配置
    private void enable(WechatDirectChannelMerchantResult merchant) {
        String backendBaseUrl = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (!this.isHttpsReady(backendBaseUrl)) {
            // 平台后端地址未配置或不是 HTTPS
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.notifyUrlInvalid");
        }
        String notifyUrl = backendBaseUrl + StrUtil.format(CALLBACK_PATH,
                merchant.getMchNo(), merchant.getChannelMchNo());
        try {
            String existing = this.queryChannelUrl(merchant);
            if (StrUtil.isBlank(existing) || !existing.equals(notifyUrl)) {
                // 微信一个商户号只有一个回调地址: 已存在不同地址时先注销再注册
                if (StrUtil.isNotBlank(existing)) {
                    this.notifyClientFacade.delete(merchant);
                }
                this.notifyClientFacade.add(merchant, notifyUrl);
            }
            this.saveConfig(merchant, true, notifyUrl, ComplaintSyncRecordStatusEnum.SUCCESS.getCode(), null);
        } catch (Exception e) {
            String errorMsg = this.rootMsg(e);
            this.saveConfig(merchant, false, notifyUrl,
                    ComplaintSyncRecordStatusEnum.FAILED.getCode(), errorMsg);
            // 投诉回调注册失败: {0}
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.notifyRegisterFail", errorMsg);
        }
    }

    /// 关闭: 注销通道地址 → 落配置(注销失败只记录, 本地仍置关闭)
    private void disable(WechatDirectChannelMerchantResult merchant) {
        String errorMsg = null;
        try {
            this.notifyClientFacade.delete(merchant);
        } catch (Exception e) {
            errorMsg = this.rootMsg(e);
            log.warn("微信投诉回调注销失败: channelMchNo={}, error={}", merchant.getChannelMchNo(), errorMsg);
        }
        String status = StrUtil.isBlank(errorMsg)
                ? ComplaintSyncRecordStatusEnum.SUCCESS.getCode()
                : ComplaintSyncRecordStatusEnum.FAILED.getCode();
        this.saveConfig(merchant, false, null, status, errorMsg);
    }

    /// 查询通道侧已注册地址(未注册返回 null)
    private String queryChannelUrl(WechatDirectChannelMerchantResult merchant) {
        DaxResult<WechatComplaintNotifyUrlResp> result = notifyClientFacade.get(merchant);
        if (result == null || result.getCode() != 0) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.notifyRegisterFail",
                    result == null ? "channel response empty" : result.getMsg());
        }
        return Objects.isNull(result.getData()) ? null : result.getData().getUrl();
    }

    /// 落配置: 新增或更新商户维度的一行
    private void saveConfig(WechatDirectChannelMerchantResult merchant, boolean enabled, String notifyUrl,
                            String registerStatus, String lastError) {
        PayComplaintNotifyConfig config = notifyConfigManager
                .findDirect(merchant.getMchNo(), CHANNEL, PLATFORM, merchant.getChannelMchNo())
                .orElse(null);
        boolean create = Objects.isNull(config);
        if (create) {
            config = new PayComplaintNotifyConfig();
            config.setMchNo(merchant.getMchNo());
            config.setChannel(CHANNEL);
            config.setPlatform(PLATFORM);
            config.setChannelMchNo(merchant.getChannelMchNo());
        }
        config.setProduct(merchant.getProduct())
                .setEnabled(enabled)
                .setNotifyUrl(notifyUrl)
                .setRegisterStatus(registerStatus)
                .setLastRegisterTime(OffsetDateTime.now())
                .setLastError(this.truncate(lastError));
        if (create) {
            notifyConfigManager.save(config);
        } else {
            notifyConfigManager.updateById(config);
        }
    }

    /// 后端地址是否可用于注册(必须 HTTPS)
    private boolean isHttpsReady(String backendBaseUrl) {
        return StrUtil.isNotBlank(backendBaseUrl)
                && backendBaseUrl.toLowerCase().startsWith("https://");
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

    /// 截断到列长度上限
    private String truncate(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        return text.length() <= ERROR_MSG_MAX_LENGTH ? text : text.substring(0, ERROR_MSG_MAX_LENGTH);
    }
}
