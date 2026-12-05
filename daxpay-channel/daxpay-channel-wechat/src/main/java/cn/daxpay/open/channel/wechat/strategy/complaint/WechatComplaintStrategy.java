package cn.daxpay.open.channel.wechat.strategy.complaint;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.service.direct.WechatDirectConfigAssembler;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvConfigAssembler;
import cn.daxpay.open.channel.wechat.service.payment.complaint.WechatComplaintService;
import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.ComplaintSyncContext;
import cn.daxpay.open.payment.strategy.complaint.ComplaintTimeLimit;
import cn.daxpay.open.payment.strategy.complaint.DownloadImageContext;
import cn.daxpay.open.payment.strategy.complaint.FinishContext;
import cn.daxpay.open.payment.strategy.complaint.ReplyContext;
import cn.daxpay.open.payment.strategy.complaint.SingleComplaintContext;
import cn.daxpay.open.payment.strategy.complaint.UploadImageContext;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/// # 微信投诉策略
///
/// 投诉能力通道实现: 直连(product=wechat_pay)与服务商(product=wechat_isv)双形态,
/// 按投诉单/上下文携带的 product 分流凭证组装, 通道执行统一委托 [WechatComplaintService]。
/// 直连与服务商同属一个官方投诉平台(微信), [getPlatforms] 固定只声明 WECHAT;
/// 单 Bean 单通道, 禁止按直连/服务商拆成两个策略 Bean(工厂按通道索引, 同通道只能有一个)。
///
/// ## 能力说明
/// 微信商户投诉 v2 支持全能力(单笔回查/同步/回复/完结/凭证上传/图片代理下载);
/// 单笔回查按 complaint_id 查询详情接口(URL 仅含投诉单号, 服务商模式无需被诉商户号);
/// 用户投诉图片为临时 URL(有时效), 查看时经代理实时拉取, 过期需重新同步刷新 URL。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatComplaintStrategy extends AbsComplaintStrategy {

    private final WechatComplaintService wechatComplaintService;
    private final WechatDirectConfigAssembler wechatDirectConfigAssembler;
    private final WechatIsvConfigAssembler wechatIsvConfigAssembler;

    @Override
    public String getChannel() {
        return ChannelEnum.WECHAT.getCode();
    }

    @Override
    public Set<ComplaintPlatformEnum> getPlatforms() {
        return Set.of(ComplaintPlatformEnum.WECHAT);
    }

    @Override
    public Set<ComplaintAbility> getAbilities(ComplaintPlatformEnum platform) {
        // 能力按平台声明: 仅微信平台具备全量处理能力, 其它平台无能力
        if (platform != ComplaintPlatformEnum.WECHAT) {
            return Set.of();
        }
        return EnumSet.of(ComplaintAbility.SYNC_ONE, ComplaintAbility.SYNC, ComplaintAbility.REPLY,
                ComplaintAbility.FINISH, ComplaintAbility.UPLOAD, ComplaintAbility.IMAGE);
    }

    @Override
    public ComplaintTimeLimit getTimeLimit(ComplaintPlatformEnum platform) {
        // 微信投诉运营规则: 1 天内首回、3 天内完结; 接口不返回截止时间, 由平台按投诉时间推导
        return platform == ComplaintPlatformEnum.WECHAT ? ComplaintTimeLimit.of(24, 72) : null;
    }

    @Override
    public String finishBlockReason(ComplaintPlatformEnum platform, String status, String complaintType) {
        // 微信要求先回复用户才能反馈完结
        if (platform == ComplaintPlatformEnum.WECHAT
                && ComplaintStatusEnum.PENDING.getCode().equals(status)) {
            return "pay.error.complaint.finishBlockNeedReply";
        }
        return null;
    }

    @Override
    public ComplaintSyncBo doSyncOne(SingleComplaintContext context) {
        WechatSdkCredential credential = this.assembleCredential(
                context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        return wechatComplaintService.detail(credential, context.getChannelComplaintId());
    }

    @Override
    public List<ComplaintSyncBo> doSyncList(ComplaintSyncContext context) {
        WechatSdkCredential credential = this.assembleCredential(
                context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        return wechatComplaintService.syncList(credential, context.getStartTime(), context.getEndTime(),
                context.isWithNegos());
    }

    @Override
    public void doReply(ReplyContext context) {
        PayComplaint complaint = context.getComplaint();
        WechatSdkCredential credential = this.assembleCredential(
                complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        wechatComplaintService.reply(complaint.getChannelComplaintId(), context.getContent(),
                context.getImageIds(), credential);
    }

    @Override
    public void doFinish(FinishContext context) {
        PayComplaint complaint = context.getComplaint();
        WechatSdkCredential credential = this.assembleCredential(
                complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        wechatComplaintService.finish(complaint.getChannelComplaintId(), credential);
    }

    @Override
    public String doUploadImage(UploadImageContext context) {
        WechatSdkCredential credential = this.assembleCredential(
                context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        return wechatComplaintService.uploadImage(context.getFileName(), context.getFileBase64(), credential);
    }

    @Override
    public byte[] doDownloadImage(DownloadImageContext context) {
        PayComplaint complaint = context.getComplaint();
        WechatSdkCredential credential = this.assembleCredential(
                complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        return wechatComplaintService.downloadImage(context.getMediaId(), credential);
    }

    /// 按产品形态分流凭证组装(服务商 / 直连), 投诉不解析应用
    ///
    /// 微信投诉 v2 接口不读 sp_appid/sub_appid/AppId(子应用 complaint 仅用密钥与商户号),
    /// 故按运营/回调场景组装基础凭证, 应用字段留空, 避免运维场景被应用配置缺失阻断。
    private WechatSdkCredential assembleCredential(String mchNo, String channelMchNo, String product) {
        if (ProductEnum.WECHAT_ISV.getCode().equals(product)) {
            return wechatIsvConfigAssembler.buildComplaintConfig(mchNo, channelMchNo);
        }
        return wechatDirectConfigAssembler.buildComplaintConfig(mchNo, channelMchNo);
    }
}
