package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintStrategyFactory;
import cn.daxpay.open.payment.strategy.complaint.ComplaintTimeLimit;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintNegoSyncBo;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNegoManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNego;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintNegoDirectionEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.util.TradeNoGenerateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/// # 投诉本地落库事务服务
///
/// 独立 Bean 承载投诉域的**数据库短事务**, 与 [ComplaintService] 的通道调用严格分离:
/// 通道调用在事务外, 成功后经本类落库; 本类方法不被同类自调用, @Transactional 正常生效。
/// 覆盖三类写入: 同步落库(幂等)、本地回复记录、完结终态。
///
/// 租户列显式赋值: 同步/回复线程可能无 HTTP 上下文(定时/异步), 主表与子表均显式 setMchNo
/// (父类 setter 返回父类型, 一律单独赋值不链式)。
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintSyncTxService {

    private final PayComplaintManager payComplaintManager;
    private final PayComplaintNegoManager payComplaintNegoManager;
    private final PayTradeManager payTradeManager;
    private final PlatformConfigProperties platformConfigProperties;
    private final ComplaintEventNotifier complaintEventNotifier;

    /// 落库单条同步结果(新增或更新 + 订单反查 + 协商记录增量)
    ///
    /// 幂等键: 通道 + 投诉平台 + 渠道投诉ID; 协商记录按 channelNegoId 幂等。
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateSync(String mchNo, String channel, String channelMchNo, String product,
                                 ComplaintSyncBo bo) {
        OffsetDateTime now = OffsetDateTime.now();
        // 投诉平台为幂等键的一部分, 缺失/非法按单条异常处理(由同步循环 catch 隔离)
        ComplaintPlatformEnum platform = ComplaintPlatformEnum.findByCodeOrNull(bo.getPlatform());
        if (platform == null) {
            // 通用: 未知类型: {0}
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.common.enumUnknown", bo.getPlatform());
        }
        Optional<PayComplaint> existing = payComplaintManager
                .findByChannelAndPlatformAndChannelComplaintId(channel, platform.getCode(), bo.getChannelComplaintId());
        boolean isNew = existing.isEmpty();
        PayComplaint complaint;
        if (existing.isPresent()) {
            complaint = existing.get();
            if (isAggregatedComplaint(complaint) && (!Objects.equals(complaint.getMchNo(), mchNo)
                    || !Objects.equals(complaint.getChannelMchNo(), channelMchNo)
                    || !Objects.equals(complaint.getProduct(), product))) {
                // 投诉单不属于当前通道商户或产品
                throw new BizInfoException(CommonCode.FAIL_CODE, "pay.complaintExtension.owner");
            }
        } else {
            complaint = new PayComplaint()
                    .setComplaintNo(TradeNoGenerateUtil.complaint())
                    .setChannel(channel)
                    .setPlatform(platform.getCode())
                    .setProduct(product)
                    .setChannelMchNo(channelMchNo)
                    .setChannelComplaintId(bo.getChannelComplaintId())
                    .setReplyCount(0)
                    .setOverdue(false)
                    .setFirstReplyOverdue(false);
            // 新增时必须显式赋租户列(轮询线程无商户上下文), 父类 setter 返回父类型, 单独赋值
            complaint.setMchNo(mchNo);
        }

        // 通道侧字段覆盖(白名单; platform/channelComplaintId 等身份列由实体 updateStrategy 保护)
        complaint.setOutTradeNo(bo.getOutTradeNo())
                .setOutOrderNo(bo.getOutOrderNo())
                .setAmount(bo.getAmount())
                .setComplaintType(bo.getComplaintType())
                .setComplaintReason(bo.getComplaintReason())
                .setComplaintContent(bo.getComplaintContent())
                .setPayerName(bo.getPayerName())
                .setPayerContact(bo.getPayerContact())
                .setChannelStatus(bo.getChannelStatus())
                .setSyncTime(now);
        // 处理时限: 通道返回才覆盖, 避免本次未返回把已推导/通道此前返回的值抹掉
        if (bo.getDeadline() != null) {
            complaint.setDeadline(bo.getDeadline());
        }
        // 完结宽限期: 本地已完结后短时间内同步到非终态不覆盖本地状态, 只更新通道原始状态与报文
        boolean inFinishGrace = ComplaintStatusEnum.FINISHED.getCode().equals(complaint.getStatus())
                && complaint.getFinishTime() != null
                && complaint.getFinishTime().plus(platformConfigProperties.getComplaintFinishGrace()).isAfter(now);
        if (!inFinishGrace || ComplaintStatusEnum.FINISHED.getCode().equals(bo.getStatus())) {
            complaint.setStatus(bo.getStatus());
        }
        // 完结时间: 通道返回才覆盖, 避免本次未返回把本地已有值抹掉
        if (bo.getFinishTime() != null) {
            complaint.setFinishTime(bo.getFinishTime());
        }
        // 通道不提供完结时间(如微信), 首次同步到完结时以同步时间补记, 避免详情页出现"已完结 · -"
        if (ComplaintStatusEnum.FINISHED.getCode().equals(bo.getStatus()) && complaint.getFinishTime() == null) {
            complaint.setFinishTime(now);
        }
        // 投诉发生时间: 通道返回优先, 缺省以首次同步时间兜底(历史老单按实际接收时间展示)
        if (bo.getComplaintTime() != null) {
            complaint.setComplaintTime(bo.getComplaintTime());
        } else if (complaint.getComplaintTime() == null) {
            complaint.setComplaintTime(now);
        }
        // 以下字段仅非空时覆盖, 避免通道本次未返回把本地已有信息抹掉
        if (bo.getReplyCount() != null) {
            complaint.setReplyCount(bo.getReplyCount());
        }
        if (StrUtil.isNotBlank(bo.getRawJson())) {
            complaint.setRawJson(bo.getRawJson());
        }
        if (bo.getImageUrls() != null && !bo.getImageUrls().isEmpty()) {
            complaint.setPayerImageIds(JSONUtil.toJsonStr(bo.getImageUrls()));
        }
        if (StrUtil.isNotBlank(bo.getUpgradeContent())) {
            complaint.setUpgradeContent(bo.getUpgradeContent());
        }
        if (StrUtil.isNotBlank(bo.getComplainUrl())) {
            complaint.setComplainUrl(bo.getComplainUrl());
        }

        // 订单反查: 优先通道交易号, 其次商户侧交易号(上送通道的关系号), 反查失败不影响投诉单落库;
        // 交易号或应用号缺任一都重查一次, 便于历史数据补齐应用归属
        if (StrUtil.isBlank(complaint.getTradeNo()) || StrUtil.isBlank(complaint.getAppId())) {
            try {
                lookupTrade(complaint).ifPresent(trade -> {
                    complaint.setTradeNo(trade.getTradeNo());
                    // 应用归属快照: 多应用共享同一通道商户时, 用于按应用展示/筛选
                    complaint.setAppId(trade.getAppId());
                });
            } catch (Exception e) {
                log.warn("投诉单反查订单失败, 跳过关联: complaintNo={}, outTradeNo={}, outOrderNo={}",
                        complaint.getComplaintNo(), complaint.getOutTradeNo(), complaint.getOutOrderNo(), e);
            }
        }

        // 时效: 首次回复取通道协商记录中最早的商家回复, 截止时间按通道时限推导(须在落库前算好)
        this.fillFirstReplyTime(complaint, bo);
        this.fillDeadlines(complaint);
        if (complaint.getFirstReplyTime() != null) {
            complaint.setFirstReplyOverdue(false);
        }

        payComplaintManager.saveOrUpdate(complaint);

        // 协商记录增量落库(按 channelNegoId 幂等)
        // 每批新增用户留言通知一次。已存在的协商记录不会参与本批去重。
        Long newUserNegoId = null;
        if (bo.getNegos() != null) {
            for (ComplaintNegoSyncBo negoBo : bo.getNegos()) {
                // 图片凭证: 凭证 ID 与图片 URL 二选一按通道填充, 合并去重后落 JSON
                List<String> negoImages = new ArrayList<>(negoBo.getImageIds());
                if (negoBo.getImageUrls() != null) {
                    negoBo.getImageUrls().stream()
                            .filter(url -> !negoImages.contains(url))
                            .forEach(negoImages::add);
                }
                PayComplaintNego existed = payComplaintNegoManager
                        .findByChannelNegoId(complaint.getId(), negoBo.getChannelNegoId());
                if (existed == null) {
                    // 本地回复与通道回查的同一留言合并: 绑定 channelNegoId 并续用同步图片资源,
                    // 避免时间线出现两条重复气泡(本地记录只有上传 media_id, 不可再下载)
                    PayComplaintNego local = payComplaintNegoManager
                            .findLocalReplyCandidate(complaint.getId(), negoBo.getContent(), negoBo.getNegoTime());
                    if (local != null) {
                        payComplaintNegoManager.lambdaUpdate()
                                .eq(PayComplaintNego::getId, local.getId())
                                .set(PayComplaintNego::getChannelNegoId, negoBo.getChannelNegoId())
                                .set(!negoImages.isEmpty(), PayComplaintNego::getImageIds,
                                        negoImages.isEmpty() ? null : JSONUtil.toJsonStr(negoImages))
                                .update();
                        continue;
                    }
                }
                if (existed != null) {
                    // 历史重复数据自愈: 同步行与本地回复是同一留言时, 由本地行承接图片并删除重复行
                    if (ComplaintNegoDirectionEnum.MERCHANT.getCode().equals(negoBo.getDirection())
                            && "sync".equals(existed.getSource())) {
                        PayComplaintNego local = payComplaintNegoManager
                                .findLocalReplyCandidate(complaint.getId(), negoBo.getContent(), negoBo.getNegoTime());
                        if (local != null) {
                            String mergedImages = negoImages.isEmpty() ? existed.getImageIds()
                                    : JSONUtil.toJsonStr(negoImages);
                            // 先逻辑删除同步行(唯一索引仅约束 deleted=false), 再回填本地行, 避免通道记录ID唯一冲突
                            payComplaintNegoManager.deleteById(existed.getId());
                            payComplaintNegoManager.lambdaUpdate()
                                    .eq(PayComplaintNego::getId, local.getId())
                                    .set(PayComplaintNego::getChannelNegoId, negoBo.getChannelNegoId())
                                    .set(mergedImages != null, PayComplaintNego::getImageIds, mergedImages)
                                    .update();
                            continue;
                        }
                    }
                    // 微信协商图片为带时效的临时 URL, 每次回查都会换新; 不刷新则过期后再也拉不回来
                    if (!negoImages.isEmpty()) {
                        existed.setImageIds(JSONUtil.toJsonStr(negoImages));
                        payComplaintNegoManager.updateById(existed);
                    }
                    continue;
                }
                PayComplaintNego nego = new PayComplaintNego()
                        .setComplaintId(complaint.getId())
                        .setDirection(negoBo.getDirection())
                        .setContent(negoBo.getContent())
                        .setImageIds(negoImages.isEmpty() ? null : JSONUtil.toJsonStr(negoImages))
                        .setSource("sync")
                        .setChannelNegoId(negoBo.getChannelNegoId())
                        .setNegoTime(negoBo.getNegoTime());
                // 子表同样显式赋租户列(父类 setter 返回父类型, 单独赋值)
                nego.setMchNo(complaint.getMchNo());
                payComplaintNegoManager.save(nego);
                if (ComplaintNegoDirectionEnum.USER.getCode().equals(negoBo.getDirection())) {
                    newUserNegoId = nego.getId();
                }
            }
        }

        // 站内消息: 新投诉/用户追加留言/用户申请退款(历史老单补拉不重复轰炸)
        this.notifyAfterSync(complaint, bo, isNew, newUserNegoId);
    }

    /// 首次回复时间: 通道协商记录里最早的商家回复; 无协商明细但通道已给回复次数时以本次同步时间兜底
    private void fillFirstReplyTime(PayComplaint complaint, ComplaintSyncBo bo) {
        if (complaint.getFirstReplyTime() != null) {
            return;
        }
        OffsetDateTime earliest = null;
        if (bo.getNegos() != null) {
            for (ComplaintNegoSyncBo negoBo : bo.getNegos()) {
                boolean merchantReply = ComplaintNegoDirectionEnum.MERCHANT.getCode().equals(negoBo.getDirection())
                        || ComplaintNegoDirectionEnum.PLATFORM.getCode().equals(negoBo.getDirection());
                if (merchantReply
                        && negoBo.getNegoTime() != null
                        && (earliest == null || negoBo.getNegoTime().isBefore(earliest))) {
                    earliest = negoBo.getNegoTime();
                }
            }
        }
        if (earliest != null) {
            complaint.setFirstReplyTime(earliest);
        } else if (bo.getReplyCount() != null && bo.getReplyCount() > 0) {
            // 通道只给回复次数(无协商明细): 首次观测到已回复即以本次同步时间记
            complaint.setFirstReplyTime(OffsetDateTime.now());
        }
    }

    /// 按策略声明的通道时限推导首响/完结截止时间; 通道已返回截止时间时不覆盖
    ///
    /// 平台配置可按通道覆盖策略声明的小时数(见 [PlatformConfigProperties#getComplaintFirstReplyHours]),
    /// 支付宝等接口直接返回截止时间的通道不推导。
    private void fillDeadlines(PayComplaint complaint) {
        ComplaintPlatformEnum platform = ComplaintPlatformEnum.findByCodeOrNull(complaint.getPlatform());
        if (platform == null) {
            return;
        }
        Optional<AbsComplaintStrategy> strategy = ComplaintStrategyFactory.findOptionally(complaint.getChannel());
        if (strategy.isEmpty()) {
            return;
        }
        ComplaintTimeLimit limit = strategy.get().getTimeLimit(platform);
        if (limit == null) {
            // 支付宝等接口直接返回截止时间, 不推导
            return;
        }
        OffsetDateTime base = complaint.getComplaintTime() != null
                ? complaint.getComplaintTime() : OffsetDateTime.now();
        int firstHours = platformConfigProperties.getComplaintFirstReplyHours()
                .getOrDefault(complaint.getChannel(), limit.firstReplyHours());
        int finishHours = platformConfigProperties.getComplaintFinishHours()
                .getOrDefault(complaint.getChannel(), limit.finishHours());
        if (complaint.getFirstReplyDeadline() == null) {
            complaint.setFirstReplyDeadline(base.plusHours(firstHours));
        }
        if (complaint.getDeadline() == null) {
            complaint.setDeadline(base.plusHours(finishHours));
        }
    }

    /// 同步后的站内消息(仅近 24 小时投诉, 避免首次深补拉把 30 天历史单全部推送)
    private void notifyAfterSync(PayComplaint complaint, ComplaintSyncBo bo, boolean isNew, Long newUserNegoId) {
        if (ComplaintStatusEnum.FINISHED.getCode().equals(complaint.getStatus())) {
            return;
        }
        OffsetDateTime complaintTime = complaint.getComplaintTime();
        boolean recent = complaintTime == null || complaintTime.isAfter(OffsetDateTime.now().minusHours(24));
        if (!recent) {
            return;
        }
        if (isNew) {
            complaintEventNotifier.created(complaint);
            if (this.isRefundComplaint(bo)) {
                complaintEventNotifier.refundRequested(complaint);
            }
            return;
        }
        if (newUserNegoId != null) {
            complaintEventNotifier.messageAdded(complaint, newUserNegoId);
        }
    }

    /// 退款类投诉识别(通道类型/原因/内容任一命中退款关键字; 无结构化类型时按文本兜底)
    private boolean isRefundComplaint(ComplaintSyncBo bo) {
        String text = StrUtil.blankToDefault(bo.getComplaintType(), "")
                + StrUtil.blankToDefault(bo.getComplaintReason(), "")
                + StrUtil.blankToDefault(bo.getComplaintContent(), "");
        return text.contains("退款") || text.contains("退货") || text.contains("退费");
    }

    /// 按投诉关联交易反查本地资金交易(优先通道交易号, 其次上送通道的关系号)
    ///
    /// 两个 Manager 方法均按当前租户隔离, 同步线程由调用方装入 mchNo 上下文。
    private Optional<PayTrade> lookupTrade(PayComplaint complaint) {
        if (StrUtil.isNotBlank(complaint.getOutOrderNo())) {
            Optional<PayTrade> trade = payTradeManager.findByOutOrderNo(complaint.getOutOrderNo())
                    .filter(item -> matchesTradeOwner(complaint, item));
            if (trade.isPresent()) {
                return trade;
            }
        }
        if (StrUtil.isNotBlank(complaint.getOutTradeNo())) {
            return payTradeManager.findByRelationOrderNo(complaint.getOutTradeNo())
                    .filter(item -> matchesTradeOwner(complaint, item))
                    .or(() -> isAggregatedComplaint(complaint)
                            ? payTradeManager.findByTradeNo(complaint.getOutTradeNo())
                                    .filter(item -> matchesTradeOwner(complaint, item))
                            : Optional.empty());
        }
        return Optional.empty();
    }

    private boolean matchesTradeOwner(PayComplaint complaint, PayTrade trade) {
        return !isAggregatedComplaint(complaint) || (Objects.equals(complaint.getMchNo(), trade.getMchNo())
                && Objects.equals(complaint.getChannel(), trade.getChannel())
                && Objects.equals(complaint.getChannelMchNo(), trade.getChannelMchNo()));
    }

    private boolean isAggregatedComplaint(PayComplaint complaint) {
        return ChannelEnum.HUIFU.getCode().equals(complaint.getChannel())
                || ChannelEnum.YEE_PAY.getCode().equals(complaint.getChannel());
    }

    /// 落本地回复记录(通道回复已成功): 协商记录 + 回复次数+1 + 待处理→处理中
    ///
    /// @param direction 回复方向(商户端回复记 merchant, 运营代回复记 platform)
    @Transactional(rollbackFor = Exception.class)
    public void saveReply(Long complaintId, String content, List<String> imageTokens,
                          Long operatorId, String operatorName, String direction) {
        PayComplaint complaint = payComplaintManager.findById(complaintId)
                .orElseThrow(() -> new DataNotExistException("pay.error.complaint.notFound"));
        PayComplaintNego nego = new PayComplaintNego()
                .setComplaintId(complaint.getId())
                .setDirection(direction)
                .setContent(content)
                .setImageIds(imageTokens == null || imageTokens.isEmpty() ? null : JSONUtil.toJsonStr(imageTokens))
                .setSource("local")
                .setOperatorId(operatorId)
                .setOperatorName(operatorName)
                .setNegoTime(OffsetDateTime.now());
        // 子表显式赋租户列(父类 setter 返回父类型, 单独赋值)
        nego.setMchNo(complaint.getMchNo());
        payComplaintNegoManager.save(nego);

        // 回复次数+1; 待处理 → 处理中(overdue 不回退)
        complaint.setReplyCount((complaint.getReplyCount() == null ? 0 : complaint.getReplyCount()) + 1);
        if (ComplaintStatusEnum.PENDING.getCode().equals(complaint.getStatus())) {
            complaint.setStatus(ComplaintStatusEnum.PROCESSING.getCode());
        }
        // 首次回复时间与首响超时标记(已回复即清零, 标记只表达当前是否欠首响)
        if (complaint.getFirstReplyTime() == null) {
            complaint.setFirstReplyTime(nego.getNegoTime());
        }
        complaint.setFirstReplyOverdue(false);
        payComplaintManager.updateById(complaint);
    }

    /// 落本地完结终态(通道完结已成功)
    @Transactional(rollbackFor = Exception.class)
    public void markFinished(Long complaintId) {
        PayComplaint complaint = payComplaintManager.findById(complaintId)
                .orElseThrow(() -> new DataNotExistException("pay.error.complaint.notFound"));
        complaint.setStatus(ComplaintStatusEnum.FINISHED.getCode())
                .setFinishTime(OffsetDateTime.now());
        payComplaintManager.updateById(complaint);
    }
}
