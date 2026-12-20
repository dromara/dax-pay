package cn.daxpay.open.channel.alipay.strategy.complaint;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintReplyReq;
import cn.daxpay.open.channel.alipay.service.direct.AlipayDirectConfigAssembler;
import cn.daxpay.open.channel.alipay.service.isv.AlipayIsvConfigAssembler;
import cn.daxpay.open.channel.alipay.service.payment.complaint.AlipayComplaintService;
import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.ComplaintSyncContext;
import cn.daxpay.open.payment.strategy.complaint.FinishContext;
import cn.daxpay.open.payment.strategy.complaint.ReplyContext;
import cn.daxpay.open.payment.strategy.complaint.SingleComplaintContext;
import cn.daxpay.open.payment.strategy.complaint.UploadImageContext;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/// # 支付宝投诉策略
///
/// 投诉能力通道实现: 直连(product=alipay)与服务商代调用(product=alipay_isv)双形态,
/// 按投诉单/上下文携带的 product 分流凭证组装, 通道执行统一委托 [AlipayComplaintService]。
/// 直连与服务商同属一个官方投诉平台(支付宝), [getPlatforms] 固定只声明 ALIPAY;
/// 单 Bean 单通道, 禁止按直连/服务商拆成两个策略 Bean(工厂按通道索引, 同通道只能有一个)。
///
/// ## 能力说明
/// 支付宝消费者投诉支持 同步/单笔回查/回复/完结/凭证上传; 用户投诉图片为公网 URL 无需代理下载, 不声明 IMAGE 能力。
/// 图片凭证编码: 上传返回 `fileUrl|fileKey`(微信为 mediaId), 回复时由本策略拆分还原为图片项。
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayComplaintStrategy extends AbsComplaintStrategy {

    /// 图片凭证令牌 fileUrl 与 fileKey 的分隔符(正则写法, 与上传侧拼接格式对应)
    private static final String IMAGE_TOKEN_SEPARATOR = "\\|";

    private final AlipayComplaintService alipayComplaintService;
    private final AlipayDirectConfigAssembler alipayDirectConfigAssembler;
    private final AlipayIsvConfigAssembler alipayIsvConfigAssembler;

    @Override
    public String getChannel() {
        return ChannelEnum.ALIPAY.getCode();
    }

    @Override
    public Set<ComplaintPlatformEnum> getPlatforms() {
        return Set.of(ComplaintPlatformEnum.ALIPAY);
    }

    @Override
    public Set<ComplaintAbility> getAbilities(ComplaintPlatformEnum platform) {
        // 能力按平台声明: 仅支付宝平台具备处理能力, 其它平台无能力;
        // 支付宝用户投诉图片为公网 URL, 无代理下载能力故不声明 IMAGE
        if (platform != ComplaintPlatformEnum.ALIPAY) {
            return Set.of();
        }
        return EnumSet.of(ComplaintAbility.SYNC, ComplaintAbility.SYNC_ONE, ComplaintAbility.REPLY,
                ComplaintAbility.FINISH, ComplaintAbility.UPLOAD);
    }

    @Override
    public List<ComplaintSyncBo> doSyncList(ComplaintSyncContext context) {
        AlipaySdkCredential credential = this.assembleCredential(
                context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        return alipayComplaintService.syncList(credential, context.getStartTime(), context.getEndTime());
    }

    @Override
    public ComplaintSyncBo doSyncOne(SingleComplaintContext context) {
        AlipaySdkCredential credential = this.assembleCredential(
                context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        // 支付宝 RiskGO 无协商历史, 单笔回查结果直接作为同步结果落库
        return alipayComplaintService.detail(credential, context.getChannelComplaintId());
    }

    @Override
    public void doReply(ReplyContext context) {
        PayComplaint complaint = context.getComplaint();
        AlipaySdkCredential credential = this.assembleCredential(
                complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        // 图片凭证解码: 上传返回 fileUrl|fileKey 拼接令牌, 回复时拆回图片项
        List<AlipayComplaintReplyReq.ImageItem> imageItems = new ArrayList<>();
        if (context.getImageIds() != null) {
            for (String token : context.getImageIds()) {
                String[] parts = token.split(IMAGE_TOKEN_SEPARATOR);
                if (parts.length == 2) {
                    imageItems.add(new AlipayComplaintReplyReq.ImageItem()
                            .setImgUrl(parts[0])
                            .setImgUrlKey(parts[1]));
                }
            }
        }
        alipayComplaintService.reply(complaint.getChannelComplaintId(), context.getContent(), imageItems, credential);
    }

    @Override
    public void doFinish(FinishContext context) {
        PayComplaint complaint = context.getComplaint();
        AlipaySdkCredential credential = this.assembleCredential(
                complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        alipayComplaintService.finish(complaint.getChannelComplaintId(),
                context.getResultCode(), context.getContent(), credential);
    }

    /// 支付宝 RiskGO 六种处理结果码
    /// (支付宝官方枚举值: REFUND 已退款 / OTHER_CHANNEL_REFUND 其他渠道已退款 / RECTIFICATION_NO_REFUND 不涉及退款已整改 /
    /// CONSENSUS_WITH_CLIENT 已联系用户协商一致 / SUBMIT_PROOF_NOT_CONTACTED 不认可举报的证明材料 / ORTHER 其他)
    private static final Set<String> PROCESS_CODES = Set.of(
            "REFUND", "OTHER_CHANNEL_REFUND", "RECTIFICATION_NO_REFUND",
            "CONSENSUS_WITH_CLIENT", "SUBMIT_PROOF_NOT_CONTACTED", "ORTHER");

    /// 无需填写完结说明的结果码(已退款/已提交证明)
    /// (支付宝官方规定: 除 REFUND、SUBMIT_PROOF_NOT_CONTACTED 外的其余结果码必须填写完结留言 reply_content)
    private static final Set<String> NO_CONTENT_CODES = Set.of("REFUND", "SUBMIT_PROOF_NOT_CONTACTED");

    @Override
    public void validateFinish(ComplaintPlatformEnum platform, String resultCode, String content) {
        if (platform != ComplaintPlatformEnum.ALIPAY) {
            return;
        }
        if (StrUtil.isBlank(resultCode)) {
            // 支付宝完结必须选择处理结果, 不能沿用固定值「已退款」
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.finishResultRequired");
        }
        if (!PROCESS_CODES.contains(resultCode)) {
            // 投诉处理结果不合法: {0}
            throw new BizInfoException(CommonCode.FAIL_CODE,
                    "pay.error.complaint.finishResultInvalid", resultCode);
        }
        if (!NO_CONTENT_CODES.contains(resultCode) && StrUtil.isBlank(content)) {
            // 除已退款/已提交证明外必须填写处理说明
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.finishContentRequired");
        }
    }

    @Override
    public String doUploadImage(UploadImageContext context) {
        AlipaySdkCredential credential = this.assembleCredential(
                context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        return alipayComplaintService.uploadImage(context.getFileName(), context.getFileBase64(), credential);
    }

    /// 按产品形态分流凭证组装(服务商代调用 / 直连)
    ///
    /// 服务商模式复用授权绑定的 appAuthToken 凭证组装(应用维度由服务商应用统一承担);
    /// 直连模式要求通道商户已绑定所属商户的应用, 否则抛"未配置投诉对应的应用"业务异常。
    private AlipaySdkCredential assembleCredential(String mchNo, String channelMchNo, String product) {
        if (ProductEnum.ALIPAY_ISV.getCode().equals(product)) {
            // 服务商按通道商户精确定位授权绑定, 防多绑定时取到其他绑定的令牌
            return alipayIsvConfigAssembler.buildConfig(mchNo, channelMchNo);
        }
        return alipayDirectConfigAssembler.buildComplaintConfig(mchNo, channelMchNo);
    }
}
