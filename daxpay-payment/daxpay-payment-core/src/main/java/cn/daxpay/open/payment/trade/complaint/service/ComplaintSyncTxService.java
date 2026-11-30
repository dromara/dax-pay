package cn.daxpay.open.payment.trade.complaint.service;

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
import cn.daxpay.open.platform.core.code.CommonCode;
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
        PayComplaint complaint;
        if (existing.isPresent()) {
            complaint = existing.get();
        } else {
            complaint = new PayComplaint()
                    .setComplaintNo(TradeNoGenerateUtil.complaint())
                    .setChannel(channel)
                    .setPlatform(platform.getCode())
                    .setProduct(product)
                    .setChannelMchNo(channelMchNo)
                    .setChannelComplaintId(bo.getChannelComplaintId())
                    .setReplyCount(0)
                    .setOverdue(false);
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
                .setStatus(bo.getStatus())
                .setChannelStatus(bo.getChannelStatus())
                .setComplaintTime(bo.getComplaintTime())
                .setDeadline(bo.getDeadline())
                .setFinishTime(bo.getFinishTime())
                .setSyncTime(now);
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

        payComplaintManager.saveOrUpdate(complaint);

        // 协商记录增量落库(按 channelNegoId 幂等)
        if (bo.getNegos() != null) {
            for (ComplaintNegoSyncBo negoBo : bo.getNegos()) {
                if (payComplaintNegoManager.existsByChannelNegoId(complaint.getId(), negoBo.getChannelNegoId())) {
                    continue;
                }
                // 图片凭证: 凭证 ID 与图片 URL 二选一按通道填充, 合并去重后落 JSON
                List<String> negoImages = new ArrayList<>(negoBo.getImageIds());
                if (negoBo.getImageUrls() != null) {
                    negoBo.getImageUrls().stream()
                            .filter(url -> !negoImages.contains(url))
                            .forEach(negoImages::add);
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
            }
        }
    }

    /// 按投诉关联交易反查本地资金交易(优先通道交易号, 其次上送通道的关系号)
    ///
    /// 两个 Manager 方法均按当前租户隔离, 同步线程由调用方装入 mchNo 上下文。
    private Optional<PayTrade> lookupTrade(PayComplaint complaint) {
        if (StrUtil.isNotBlank(complaint.getOutOrderNo())) {
            Optional<PayTrade> trade = payTradeManager.findByOutOrderNo(complaint.getOutOrderNo());
            if (trade.isPresent()) {
                return trade;
            }
        }
        if (StrUtil.isNotBlank(complaint.getOutTradeNo())) {
            return payTradeManager.findByRelationOrderNo(complaint.getOutTradeNo());
        }
        return Optional.empty();
    }

    /// 落本地回复记录(通道回复已成功): 协商记录 + 回复次数+1 + 待处理→处理中
    @Transactional(rollbackFor = Exception.class)
    public void saveReply(Long complaintId, String content, List<String> imageTokens,
                          Long operatorId, String operatorName) {
        PayComplaint complaint = payComplaintManager.findById(complaintId)
                .orElseThrow(() -> new DataNotExistException("pay.error.complaint.notFound"));
        PayComplaintNego nego = new PayComplaintNego()
                .setComplaintId(complaint.getId())
                .setDirection(ComplaintNegoDirectionEnum.MERCHANT.getCode())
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
