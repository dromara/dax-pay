package cn.daxpay.open.channel.wechat.strategy.direct.alloc;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.dao.direct.WechatDirectAllocReceiverManager;
import cn.daxpay.open.channel.wechat.service.direct.WechatDirectConfigAssembler;
import cn.daxpay.open.channel.wechat.service.payment.alloc.WechatAllocService;
import cn.daxpay.open.payment.strategy.alloc.AbsAllocStrategy;
import cn.daxpay.open.payment.strategy.alloc.AllocStrategyContext;
import cn.daxpay.open.payment.trade.alloc.bo.AllocResultBo;
import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.payment.trade.alloc.enums.AllocCapabilityEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocFinishModeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocOrderTypeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/// # 微信分账策略
///
/// 按 channel=wechat 注册。凭证组装继承原支付 capability + channelAppId。
///
/// 微信分账接口:
/// - 发起 V3 profitsharing/orders(unfreeze_unsplit 由完结模式决定: auto 随单解冻/ manual 保持冻结)
/// - 完结 V3 profitsharing/orders/unfreeze(解冻剩余资金)
/// - 同步 profitsharing/orders/{out_order_no}(分账单/完结单共用)
/// 纯查询式, 无异步回调。接收方类型: MERCHANT_ID / PERSONAL_OPENID。支持多次分账(A 档通道)。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatAllocStrategy extends AbsAllocStrategy {

    /// 微信分账支持的接收方类型
    private static final Set<String> SUPPORTED_RECEIVER_TYPES = Set.of(
            AllocReceiverTypeEnum.MERCHANT_ID.getCode(),
            AllocReceiverTypeEnum.PERSONAL_OPENID.getCode());

    private final WechatAllocService wechatAllocService;
    private final WechatDirectConfigAssembler wechatDirectConfigAssembler;
    private final WechatDirectAllocReceiverManager wechatDirectAllocReceiverManager;

    @Override
    public String getChannel() {
        return "wechat";
    }

    /// 增量能力: 多次分账 + 独立完结(unfreeze 解冻接口)
    @Override
    public Set<AllocCapabilityEnum> getCapabilities() {
        return Set.of(AllocCapabilityEnum.MULTI, AllocCapabilityEnum.FINISH);
    }

    /// 单次接收方上限 50(微信官方约束)
    @Override
    public int getMaxReceiversPerRequest() {
        return 50;
    }

    /// 支付成功后最小间隔 0 秒(微信无明确要求)
    @Override
    public int getMinDelaySecondsAfterPay() {
        return 0;
    }

    @Override
    public void doValidateParam(AllocStrategyContext context) {
        requireOrderApp(context);
        for (AllocDetail detail : context.getDetails()) {
            if (!SUPPORTED_RECEIVER_TYPES.contains(detail.getReceiverType())) {
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.channel.wechat.allocReceiverTypeInvalid", detail.getReceiverType());
            }
            if (StrUtil.isBlank(detail.getReceiverAccount())) {
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.channel.wechat.allocReceiverAccountRequired");
            }
            // 个人 openid 必填姓名
            if (AllocReceiverTypeEnum.PERSONAL_OPENID.getCode().equals(detail.getReceiverType())
                    && StrUtil.isBlank(detail.getReceiverName())) {
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "error.channel.wechat.allocPersonalNameRequired");
            }
            // openid 与发起应用一致性: openid 是 appid 维度账号, 绑定应用与分账发起应用不一致会被微信拒绝
            if (AllocReceiverTypeEnum.PERSONAL_OPENID.getCode().equals(detail.getReceiverType())) {
                this.validateReceiverAppMatch(context, detail);
            }
        }
    }

    /// 校验 openid 接收方绑定时所用应用与分账发起应用一致
    ///
    /// 仅对系统内已绑定(bound)档案校验; 查不到档案(调用方自行在通道侧绑定)或非 bound 状态放行。
    private void validateReceiverAppMatch(AllocStrategyContext context, AllocDetail detail) {
        String accountHash = SecureUtil.sha256(detail.getReceiverAccount());
        wechatDirectAllocReceiverManager.findBoundByChannelMchNoAndTypeAndHash(
                        context.getChannelMchNo(), detail.getReceiverType(), accountHash)
                .ifPresent(receiver -> {
                    if (!Objects.equals(receiver.getChannelAppId(), context.getChannelAppId())) {
                        // openid 接收方绑定于其他应用, 与分账发起应用不一致
                        throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                                "error.channel.wechat.allocReceiverAppMismatch", receiver.getChannelAppId());
                    }
                });
    }

    @Override
    public AllocResultBo doAlloc(AllocStrategyContext context) {
        requireOrderApp(context);
        WechatSdkCredential credential = buildCredential(context);
        List<WechatAllocService.AllocDetailInfo> details = buildDetailInfos(context);
        // 完结模式: auto 随单解冻剩余(unfreeze_unsplit=true), manual 保持冻结可多次分账
        boolean unfreezeUnsplit = !AllocFinishModeEnum.MANUAL.getCode()
                .equals(context.getAllocOrder().getFinishMode());
        return wechatAllocService.alloc(details,
                context.getAllocOrder().getAllocNo(),
                context.getOutOrderNo(),
                unfreezeUnsplit,
                credential);
    }

    /// 发起完结(解冻剩余冻结资金: V3 profitsharing/orders/unfreeze)
    @Override
    public AllocResultBo doFinish(AllocStrategyContext context) {
        WechatSdkCredential credential = buildCredential(context);
        return wechatAllocService.finish(context.getAllocOrder().getAllocNo(),
                context.getOutOrderNo(), credential);
    }

    @Override
    public AllocResultBo doSync(AllocStrategyContext context) {
        WechatSdkCredential credential = buildCredential(context);
        // 完结单: 无明细, 按整体完结状态推进
        if (AllocOrderTypeEnum.FINISH.getCode().equals(context.getAllocOrder().getAllocType())) {
            return wechatAllocService.syncFinish(context.getAllocOrder().getAllocNo(),
                    context.getOutOrderNo(), credential);
        }
        return wechatAllocService.sync(context.getAllocOrder().getAllocNo(),
                context.getOutOrderNo(), credential);
    }

    /// 只有发起分账会向微信上送 appid，完结和查单不依赖原应用。
    private void requireOrderApp(AllocStrategyContext context) {
        if (StrUtil.isBlank(context.getChannelAppId())) {
            // 微信分账缺少原支付应用，不能按当前绑定补齐。
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.payment.wx.appNotFound");
        }
    }

    /// 组装通道调用凭证(继承原支付 capability + channelAppId)
    private WechatSdkCredential buildCredential(AllocStrategyContext context) {
        return wechatDirectConfigAssembler.buildConfig(
                context.getMchNo(),
                context.getChannelMchNo(),
                context.getAllocOrder().getCapability(),
                context.getChannelAppId());
    }

    private List<WechatAllocService.AllocDetailInfo> buildDetailInfos(AllocStrategyContext context) {
        List<WechatAllocService.AllocDetailInfo> result = new ArrayList<>();
        for (AllocDetail detail : context.getDetails()) {
            result.add(new WechatAllocService.AllocDetailInfo(
                    detail.getReceiverType(),
                    detail.getReceiverAccount(),
                    detail.getReceiverName(),
                    detail.getAmount()));
        }
        return result;
    }
}
