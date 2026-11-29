package cn.daxpay.open.channel.wechat.service.complaint;

import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintNotifyUrlResp;
import cn.daxpay.open.channel.wechat.param.complaint.WechatIsvComplaintNotifyToggleParam;
import cn.daxpay.open.channel.wechat.result.complaint.WechatComplaintNotifyConfigResult;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNotifyConfigManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNotifyConfig;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncRecordStatusEnum;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Objects;

/// # 微信服务商投诉回调配置服务
///
/// 服务商投诉通知地址是服务商级(一个服务商一个地址, 收全部子商户推送), 因此配置行为平台级:
/// mch_no 使用平台哨兵值, 不按商户拆分。开启时向微信注册服务商回调地址, 关闭时注销。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatIsvComplaintNotifyConfigService {

    /// 支付通道
    private static final String CHANNEL = "wechat";

    /// 投诉平台
    private static final String PLATFORM = "wechat";

    /// 平台级配置的商户号哨兵(服务商密钥为平台全局唯一)
    private static final String PLATFORM_MCH_NO = "0";

    /// 服务商投诉回调路径
    private static final String CALLBACK_PATH = "/unipay/callback/wechat/isv/complaint";

    /// 注册失败原因列长度上限
    private static final int ERROR_MSG_MAX_LENGTH = 500;

    private final PlatformConfigProperties platformConfigProperties;
    private final PlatformUrlConfigService platformUrlConfigService;
    private final PayComplaintNotifyConfigManager notifyConfigManager;
    private final WechatIsvConfigAssembler isvConfigAssembler;
    private final WechatComplaintNotifyClientFacade notifyClientFacade;

    /// 查询服务商级配置(平台侧开关 + 通道侧实际注册地址)
    public WechatComplaintNotifyConfigResult get() {
        PayComplaintNotifyConfig config = notifyConfigManager
                .findIsv(PLATFORM_MCH_NO, CHANNEL, PLATFORM, ProductEnum.WECHAT_ISV.getCode())
                .orElse(null);
        String backendBaseUrl = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        WechatComplaintNotifyConfigResult result = new WechatComplaintNotifyConfigResult()
                .setMchNo(PLATFORM_MCH_NO)
                .setProduct(ProductEnum.WECHAT_ISV.getCode())
                .setGlobalEnabled(platformConfigProperties.isComplaintCallbackEnabled())
                .setEnabled(Objects.nonNull(config) && Boolean.TRUE.equals(config.getEnabled()))
                .setNotifyUrl(Objects.isNull(config) ? null : config.getNotifyUrl())
                .setRegisterStatus(Objects.isNull(config) ? null : config.getRegisterStatus())
                .setLastRegisterTime(Objects.isNull(config) ? null : config.getLastRegisterTime())
                .setLastError(Objects.isNull(config) ? null : config.getLastError())
                .setBackendBaseUrl(backendBaseUrl)
                .setHttpsReady(this.isHttpsReady(backendBaseUrl));
        try {
            result.setChannelRegisteredUrl(this.queryChannelUrl());
        } catch (Exception e) {
            log.warn("服务商投诉回调地址查询失败: error={}", e.getMessage());
        }
        return result;
    }

    /// 切换服务商级开关
    public void toggle(WechatIsvComplaintNotifyToggleParam param) {
        if (!platformConfigProperties.isComplaintCallbackEnabled()) {
            // 投诉回调功能未开启
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.callbackDisabled");
        }
        if (Boolean.TRUE.equals(param.getEnabled())) {
            this.enable();
        } else {
            this.disable();
        }
    }

    /// 开启: 校验 HTTPS → 注册(地址不同则先删后加) → 落配置
    private void enable() {
        String backendBaseUrl = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (!this.isHttpsReady(backendBaseUrl)) {
            // 平台后端地址未配置或不是 HTTPS
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.notifyUrlInvalid");
        }
        String notifyUrl = backendBaseUrl + CALLBACK_PATH;
        try {
            String existing = this.queryChannelUrl();
            if (StrUtil.isBlank(existing) || !existing.equals(notifyUrl)) {
                if (StrUtil.isNotBlank(existing)) {
                    notifyClientFacade.delete(isvConfigAssembler.buildIsvComplaintCallbackConfig());
                }
                notifyClientFacade.add(isvConfigAssembler.buildIsvComplaintCallbackConfig(), notifyUrl);
            }
            this.saveConfig(true, notifyUrl, ComplaintSyncRecordStatusEnum.SUCCESS.getCode(), null);
        } catch (Exception e) {
            String errorMsg = this.rootMsg(e);
            this.saveConfig(false, notifyUrl, ComplaintSyncRecordStatusEnum.FAILED.getCode(), errorMsg);
            // 投诉回调注册失败: {0}
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.notifyRegisterFail", errorMsg);
        }
    }

    /// 关闭: 注销通道地址 → 落配置(注销失败只记录, 本地仍置关闭)
    private void disable() {
        String errorMsg = null;
        try {
            notifyClientFacade.delete(isvConfigAssembler.buildIsvComplaintCallbackConfig());
        } catch (Exception e) {
            errorMsg = this.rootMsg(e);
            log.warn("服务商投诉回调注销失败: error={}", errorMsg);
        }
        String status = StrUtil.isBlank(errorMsg)
                ? ComplaintSyncRecordStatusEnum.SUCCESS.getCode()
                : ComplaintSyncRecordStatusEnum.FAILED.getCode();
        this.saveConfig(false, null, status, errorMsg);
    }

    /// 查询通道侧已注册地址(未注册返回 null)
    private String queryChannelUrl() {
        DaxResult<WechatComplaintNotifyUrlResp> result =
                notifyClientFacade.get(isvConfigAssembler.buildIsvComplaintCallbackConfig());
        if (result == null || result.getCode() != 0) {
            throw new IllegalStateException(result == null ? "channel response empty" : result.getMsg());
        }
        return Objects.isNull(result.getData()) ? null : result.getData().getUrl();
    }

    /// 落平台级配置
    private void saveConfig(boolean enabled, String notifyUrl, String registerStatus, String lastError) {
        String product = ProductEnum.WECHAT_ISV.getCode();
        PayComplaintNotifyConfig config = notifyConfigManager
                .findIsv(PLATFORM_MCH_NO, CHANNEL, PLATFORM, product)
                .orElse(null);
        boolean create = Objects.isNull(config);
        if (create) {
            config = new PayComplaintNotifyConfig();
            config.setMchNo(PLATFORM_MCH_NO);
            config.setChannel(CHANNEL);
            config.setPlatform(PLATFORM);
            config.setProduct(product);
        }
        config.setEnabled(enabled)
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
