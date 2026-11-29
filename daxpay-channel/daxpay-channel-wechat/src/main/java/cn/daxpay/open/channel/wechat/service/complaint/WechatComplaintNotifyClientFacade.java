package cn.daxpay.open.channel.wechat.service.complaint;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintNotifyUrlQueryReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintNotifyUrlReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintNotifyUrlResp;
import cn.daxpay.open.channel.wechat.result.direct.WechatDirectChannelMerchantResult;
import cn.daxpay.open.channel.wechat.service.direct.WechatDirectConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/// # 微信投诉回调地址客户端门面
///
/// 收敛「组装投诉凭证 + 调子应用 complaint-notifications 端点」的样板代码,
/// 供配置服务与后续服务商回调复用; 凭证走投诉专用组装(不解析应用)。
@Slf4j
@Component
@RequiredArgsConstructor
public class WechatComplaintNotifyClientFacade {

    private final WechatDirectConfigAssembler directConfigAssembler;
    private final WechatChannelClient wechatChannelClient;

    /// 注册回调地址(直连: 按通道商户组装凭证)
    public void add(WechatDirectChannelMerchantResult merchant, String url) {
        this.add(this.buildCredential(merchant), url);
    }

    /// 注册回调地址(服务商: 直接传服务商级凭证)
    public void add(WechatSdkCredential credential, String url) {
        WechatComplaintNotifyUrlReq req = new WechatComplaintNotifyUrlReq();
        req.setCredential(credential);
        req.setUrl(url);
        this.check(wechatChannelClient.complaintNotifyUrlAdd(req), "add");
    }

    /// 查询回调地址(直连)
    public DaxResult<WechatComplaintNotifyUrlResp> get(WechatDirectChannelMerchantResult merchant) {
        return this.get(this.buildCredential(merchant));
    }

    /// 查询回调地址(服务商)
    public DaxResult<WechatComplaintNotifyUrlResp> get(WechatSdkCredential credential) {
        WechatComplaintNotifyUrlQueryReq req = new WechatComplaintNotifyUrlQueryReq();
        req.setCredential(credential);
        return wechatChannelClient.complaintNotifyUrlGet(req);
    }

    /// 删除回调地址(直连)
    public void delete(WechatDirectChannelMerchantResult merchant) {
        this.delete(this.buildCredential(merchant));
    }

    /// 删除回调地址(服务商)
    public void delete(WechatSdkCredential credential) {
        WechatComplaintNotifyUrlQueryReq req = new WechatComplaintNotifyUrlQueryReq();
        req.setCredential(credential);
        this.check(wechatChannelClient.complaintNotifyUrlDelete(req), "delete");
    }

    /// 组装投诉专用凭证(不解析应用, 只装载密钥与商户号)
    private WechatSdkCredential buildCredential(WechatDirectChannelMerchantResult merchant) {
        return directConfigAssembler.buildComplaintConfig(merchant.getMchNo(), merchant.getChannelMchNo());
    }

    /// 子应用调用结果校验
    private void check(DaxResult<?> result, String action) {
        if (Objects.isNull(result) || result.getCode() != 0) {
            String msg = Objects.isNull(result) ? "channel response empty" : result.getMsg();
            throw new IllegalStateException("wechat complaint notify " + action + " failed: " + msg);
        }
    }
}
