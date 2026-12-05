package cn.daxpay.open.channel.douyin.service.payment.complaint;

import cn.daxpay.open.channel.douyin.client.DouyinChannelClient;
import cn.daxpay.open.channel.douyin.client.req.DouyinComplaintCallbackUrlReq;
import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintCallbackUrlResp;
import cn.daxpay.open.channel.douyin.service.direct.DouyinDirectConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 抖音投诉回调地址配置服务
///
/// 平台侧生成投诉回调地址(指向主应用 `/unipay/callback/{mchNo}/{channelMchNo}/douyin/complaint`),
/// 经子应用回填/查询抖音商户后台的投诉回调配置。
/// 查询失败只告警不阻断页面(不能因抖音不可达就 500), 保存失败才抛错。
@Slf4j
@Service
@RequiredArgsConstructor
public class DouyinComplaintConfigService {

    /// 投诉回调地址路径模板(hutool StrUtil#format 使用 `{}` 占位符)
    private static final String CALLBACK_PATH = "/unipay/callback/{}/{}/douyin/complaint";

    private final DouyinChannelClient douyinChannelClient;
    private final DouyinDirectConfigAssembler douyinDirectConfigAssembler;
    private final PlatformUrlConfigService platformUrlConfigService;

    /// 查询抖音侧当前投诉回调地址, 并附平台建议地址
    ///
    /// @param mchNo        商户号(凭证组装与回调地址拼接)
    /// @param channelMchNo 通道商户号(凭证组装与回调地址拼接)
    /// @return 回调地址回显(抖音侧查询失败时 callbackUrl 留空, 仅返回 suggestUrl)
    public DouyinComplaintCallbackUrlResp query(String mchNo, String channelMchNo) {
        DouyinComplaintCallbackUrlResp resp = new DouyinComplaintCallbackUrlResp()
                .setSuggestUrl(this.buildSuggestUrl(mchNo, channelMchNo));
        DouyinComplaintCallbackUrlReq req = new DouyinComplaintCallbackUrlReq();
        req.setCredential(douyinDirectConfigAssembler.buildComplaintConfig(mchNo, channelMchNo));
        DouyinComplaintCallbackUrlResp current;
        try {
            DaxResult<DouyinComplaintCallbackUrlResp> result = douyinChannelClient.complaintCallbackUrlGet(req);
            if (result.getCode() != 0 || result.getData() == null) {
                // 抖音侧不可达/未配置不阻断页面展示
                log.warn("抖音投诉回调地址查询失败: channelMchNo={}, msg={}", channelMchNo, result.getMsg());
                return resp;
            }
            current = result.getData();
        } catch (Exception e) {
            log.warn("抖音投诉回调地址查询异常: channelMchNo={}", channelMchNo, e);
            return resp;
        }
        return resp.setMchId(current.getMchId())
                .setCallbackUrl(current.getCallbackUrl())
                .setUpdatedAt(current.getUpdatedAt());
    }

    /// 回填平台投诉回调地址到抖音商户后台, 返回回填后的最新状态
    ///
    /// @param mchNo        商户号(凭证组装与回调地址拼接)
    /// @param channelMchNo 通道商户号(凭证组装与回调地址拼接)
    /// @return 回填后的回调地址回显
    public DouyinComplaintCallbackUrlResp save(String mchNo, String channelMchNo) {
        String suggestUrl = this.buildSuggestUrl(mchNo, channelMchNo);
        DouyinComplaintCallbackUrlReq req = new DouyinComplaintCallbackUrlReq();
        req.setCallbackUrl(suggestUrl);
        req.setCredential(douyinDirectConfigAssembler.buildComplaintConfig(mchNo, channelMchNo));
        DaxResult<Void> result = douyinChannelClient.complaintCallbackUrlSave(req);
        if (result.getCode() != 0) {
            log.error("抖音投诉回调地址保存失败: channelMchNo={}, msg={}", channelMchNo, result.getMsg());
            // 投诉回调注册失败: {0}
            throw new BizInfoException(CommonCode.FAIL_CODE,
                    "pay.error.complaint.notifyRegisterFail", result.getMsg());
        }
        return this.query(mchNo, channelMchNo);
    }

    /// 生成平台建议的投诉回调地址(抖音→平台)
    ///
    /// 路径约定: `{backendBaseUrl}/unipay/callback/{mchNo}/{channelMchNo}/douyin/complaint`
    private String buildSuggestUrl(String mchNo, String channelMchNo) {
        String base = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (StrUtil.isBlank(base)) {
            // 平台后端地址未配置或不是 HTTPS
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.notifyUrlInvalid");
        }
        return base + StrUtil.format(CALLBACK_PATH, mchNo, channelMchNo);
    }
}
