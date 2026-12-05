package cn.daxpay.open.channel.douyin.strategy.complaint;

import cn.daxpay.open.channel.douyin.client.credential.DouyinSdkCredential;
import cn.daxpay.open.channel.douyin.service.direct.DouyinDirectConfigAssembler;
import cn.daxpay.open.channel.douyin.service.payment.complaint.DouyinComplaintService;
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
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/// # 抖音投诉策略
///
/// 投诉能力通道实现: 抖音消费者投诉为商户维度接口(mchId + 证书), 无直连/服务商分流,
/// 凭证统一经 [DouyinDirectConfigAssembler#buildComplaintConfig] 组装(不解析应用),
/// 通道执行统一委托 [DouyinComplaintService]。
///
/// ## 能力说明
/// 抖音投诉支持全能力(同步/详情/回复/完结/上传/图片代理下载);
/// 用户投诉图片为临时 media_id, 落库在 imageUrls 列, 查看时经主应用代理实时拉取。
/// 完结前置约束: 抖音要求商家先回复用户才能反馈完结, 退款类投诉由退款链路关闭, 待处理态在本策略直接拒绝。
@Slf4j
@Service
@RequiredArgsConstructor
public class DouyinComplaintStrategy extends AbsComplaintStrategy {

    /// 退款类投诉关键字(子应用已把 REFUND 类型标准化为中文)
    private static final List<String> REFUND_TYPE_KEYWORDS = List.of("退款", "退货", "退费");

    private final DouyinComplaintService douyinComplaintService;
    private final DouyinDirectConfigAssembler douyinDirectConfigAssembler;

    @Override
    public String getChannel() {
        return ChannelEnum.DOUYIN.getCode();
    }

    @Override
    public Set<ComplaintPlatformEnum> getPlatforms() {
        return Set.of(ComplaintPlatformEnum.DOUYIN);
    }

    @Override
    public Set<ComplaintAbility> getAbilities(ComplaintPlatformEnum platform) {
        // 能力按平台声明: 仅抖音平台具备全量处理能力, 其它平台无能力;
        // 显式枚举而非 allOf, 避免枚举后续新增常量时被隐式声明为已支持
        if (platform != ComplaintPlatformEnum.DOUYIN) {
            return Set.of();
        }
        return EnumSet.of(ComplaintAbility.SYNC_ONE, ComplaintAbility.SYNC, ComplaintAbility.REPLY,
                ComplaintAbility.FINISH, ComplaintAbility.UPLOAD, ComplaintAbility.IMAGE);
    }

    @Override
    public ComplaintTimeLimit getTimeLimit(ComplaintPlatformEnum platform) {
        // 抖音投诉管理规则: 1 天内首回、3 天内完结; 接口不返回截止时间, 由平台按投诉时间推导
        return platform == ComplaintPlatformEnum.DOUYIN ? ComplaintTimeLimit.of(24, 72) : null;
    }

    @Override
    public String finishBlockReason(ComplaintPlatformEnum platform, String status, String complaintType) {
        if (platform != ComplaintPlatformEnum.DOUYIN) {
            return null;
        }
        // 抖音要求先回复用户才能反馈完结
        if (ComplaintStatusEnum.PENDING.getCode().equals(status)) {
            return "pay.error.complaint.finishBlockNeedReply";
        }
        // 退款类投诉由退款链路关闭, 不允许人工完结
        if (complaintType != null && REFUND_TYPE_KEYWORDS.stream().anyMatch(complaintType::contains)) {
            return "pay.error.complaint.finishBlockRefundType";
        }
        return null;
    }

    @Override
    public ComplaintSyncBo doSyncOne(SingleComplaintContext context) {
        DouyinSdkCredential credential = douyinDirectConfigAssembler.buildComplaintConfig(
                context.getMchNo(), context.getChannelMchNo());
        // 复用详情接口与同步 BO 转换(含协商历史), 落库幂等由内核保证
        return douyinComplaintService.detail(credential, context.getChannelComplaintId());
    }

    @Override
    public List<ComplaintSyncBo> doSyncList(ComplaintSyncContext context) {
        DouyinSdkCredential credential = douyinDirectConfigAssembler.buildComplaintConfig(
                context.getMchNo(), context.getChannelMchNo());
        return douyinComplaintService.syncList(credential, context.getStartTime(), context.getEndTime());
    }

    @Override
    public void doReply(ReplyContext context) {
        PayComplaint complaint = context.getComplaint();
        DouyinSdkCredential credential = douyinDirectConfigAssembler.buildComplaintConfig(
                complaint.getMchNo(), complaint.getChannelMchNo());
        douyinComplaintService.reply(complaint.getChannelComplaintId(), context.getContent(),
                context.getImageIds(), credential);
    }

    @Override
    public void doFinish(FinishContext context) {
        PayComplaint complaint = context.getComplaint();
        // 抖音要求先回复用户才能反馈完结, 未回复直接拒绝(避免通道侧报错后状态不明)
        if (ComplaintStatusEnum.PENDING.getCode().equals(complaint.getStatus())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.finishBlockNeedReply");
        }
        DouyinSdkCredential credential = douyinDirectConfigAssembler.buildComplaintConfig(
                complaint.getMchNo(), complaint.getChannelMchNo());
        douyinComplaintService.finish(complaint.getChannelComplaintId(), null, credential);
    }

    @Override
    public String doUploadImage(UploadImageContext context) {
        DouyinSdkCredential credential = douyinDirectConfigAssembler.buildComplaintConfig(
                context.getMchNo(), context.getChannelMchNo());
        return douyinComplaintService.uploadImage(context.getFileName(), context.getFileBase64(), credential);
    }

    @Override
    public byte[] doDownloadImage(DownloadImageContext context) {
        PayComplaint complaint = context.getComplaint();
        DouyinSdkCredential credential = douyinDirectConfigAssembler.buildComplaintConfig(
                complaint.getMchNo(), complaint.getChannelMchNo());
        return douyinComplaintService.downloadImage(complaint.getChannelComplaintId(),
                context.getMediaId(), credential);
    }
}
