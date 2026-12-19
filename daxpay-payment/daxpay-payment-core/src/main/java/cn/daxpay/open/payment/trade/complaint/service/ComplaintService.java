package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.ComplaintReplyLimit;
import cn.daxpay.open.payment.strategy.complaint.ComplaintStrategyFactory;
import cn.daxpay.open.payment.strategy.complaint.ComplaintSyncContext;
import cn.daxpay.open.payment.strategy.complaint.DownloadImageContext;
import cn.daxpay.open.payment.strategy.complaint.FinishContext;
import cn.daxpay.open.payment.strategy.complaint.ReplyContext;
import cn.daxpay.open.payment.strategy.complaint.SingleComplaintContext;
import cn.daxpay.open.payment.strategy.complaint.UploadImageContext;
import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.convert.ComplaintConvert;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNegoManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintNotifyRecordManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintNego;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintApiScopeEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintNegoDirectionEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintBatchSyncException;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintRateLimitException;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintWriteUncertainException;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNegoResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNotifyRecordResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintTodoSummaryResult;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.config.properties.PlatformConfigProperties;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.exception.business.UnsupportedAbilityException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/// # 投诉领域服务(统一门面)
///
/// 投诉域编排入口: 分页/详情/协商时间线、回复与完结(经 [ComplaintStrategyFactory] 路由到通道策略)、
/// 凭证图片上传与代理下载、超时扫描、按渠道商户同步投诉增量。
///
/// 事务边界(重要): 远程通道调用**一律在数据库事务之外**, 本地落库收敛到
/// [ComplaintSyncTxService] 的短事务方法中([ComplaintSyncTxService] 为独立 Bean,
/// 避免同类自调用导致 @Transactional 失效)。通道调用成功而本地落库失败时,
/// 下一轮同步/用户重试会按幂等键收敛。
///
/// 投诉为通道 × 投诉平台两个正交维度: 通道决定"经哪个通道执行", 平台决定"投诉来自哪个官方平台",
/// 能力集按通道+平台声明。
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintService {

    /// 回复幂等窗口(同内容重复提交按成功返回)
    private static final Duration REPLY_DEDUPE_TTL = Duration.ofSeconds(60);

    private final PayComplaintManager payComplaintManager;
    private final PayComplaintNegoManager payComplaintNegoManager;
    private final PayComplaintNotifyRecordManager payComplaintNotifyRecordManager;
    private final PayTradeManager payTradeManager;
    private final AbnormalOrderManager abnormalOrderManager;
    private final ComplaintSyncTxService complaintSyncTxService;
    private final ComplaintSyncGuard complaintSyncGuard;
    private final ComplaintEventNotifier complaintEventNotifier;
    private final PlatformConfigProperties platformConfigProperties;
    private final TransService transService;

    // ==================== 查询 ====================

    /// 分页查询(运营端全量/商户端租户隔离), 列表同样下发能力集供前端渲染操作按钮
    public PageResult<ComplaintResult> page(PageParam pageParam, ComplaintQuery query) {
        PageResult<ComplaintResult> pageResult = MpUtil.toPageResult(payComplaintManager.page(pageParam, query));
        // 列表逐条下发能力集(同通道只探测一次策略)
        Map<String, Optional<AbsComplaintStrategy>> strategyCache = new HashMap<>();
        for (ComplaintResult result : pageResult.getRecords()) {
            fillAbilities(result, strategyCache);
        }
        fillTradeAmount(pageResult.getRecords());
        transService.translate(pageResult);
        return pageResult;
    }

    /// 详情(附当前通道+平台能力集供前端渲染操作按钮)
    public ComplaintResult findById(Long id) {
        ComplaintResult result = findByIdEntity(id).toResult();
        fillAbilities(result, new HashMap<>());
        fillTradeAmount(List.of(result));
        transService.translate(result);
        return result;
    }

    /// 按投诉单ID查询实体(含不存在校验, 端侧服务复用做归属断言)
    public PayComplaint findByIdEntity(Long id) {
        return payComplaintManager.findById(id)
                .orElseThrow(() -> new DataNotExistException("pay.error.complaint.notFound"));
    }

    /// 投诉回调记录(按投诉单反查, 最近 50 条)
    ///
    /// 回调台账与投诉单解耦: 同一投诉单可能收到多条通知(创建/状态变更), 按接收顺序倒序返回。
    public List<ComplaintNotifyRecordResult> notifyRecordList(Long complaintId) {
        PayComplaint complaint = payComplaintManager.findById(complaintId)
                .orElseThrow(DataNotExistException::new);
        return payComplaintNotifyRecordManager
                .findByComplaint(complaint.getChannel(), complaint.getPlatform(),
                        complaint.getChannelComplaintId(), 50)
                .stream()
                .map(record -> new ComplaintNotifyRecordResult()
                        .setId(record.getId())
                        .setNotifyId(record.getNotifyId())
                        .setEventType(record.getEventType())
                        .setActionType(record.getActionType())
                        .setStatus(record.getStatus())
                        .setTaskId(record.getTaskId())
                        .setErrorMsg(record.getErrorMsg())
                        .setCreateTime(record.getCreateTime()))
                .toList();
    }

    /// 协商时间线(按协商时间升序)
    public List<ComplaintNegoResult> negotiationList(Long complaintId) {
        List<PayComplaintNego> negos = payComplaintNegoManager.findByComplaintId(complaintId);
        return negos.stream().map(ComplaintConvert.CONVERT::toNegoResult).toList();
    }

    /// 下发投诉单在当前通道+平台下支持的能力集(历史数据平台为空时不下发)
    ///
    /// 同时下发完结前置约束与回复限制: 前端据 finishable/finishBlockReason 禁用完结按钮,
    /// 按 replyMaxLength/replyMaxImages 限制输入, 避免各端各自硬编码。
    private void fillAbilities(ComplaintResult result,
                               Map<String, Optional<AbsComplaintStrategy>> strategyCache) {
        ComplaintPlatformEnum platform = ComplaintPlatformEnum.findByCodeOrNull(result.getPlatform());
        if (platform == null) {
            return;
        }
        strategyCache.computeIfAbsent(result.getChannel(), ComplaintStrategyFactory::findOptionally)
                .filter(strategy -> strategy.supportsProduct(result.getProduct()))
                .ifPresent(strategy -> {
                    result.setAbilities(
                            strategy.getAbilities(platform).stream().map(Enum::name).toList());
                    String blockReasonKey = strategy.finishBlockReason(platform, result.getStatus(),
                            result.getComplaintType());
                    result.setFinishBlockReason(StrUtil.isBlank(blockReasonKey) ? null : I18nUtil.get(blockReasonKey));
                    result.setFinishable(StrUtil.isBlank(blockReasonKey));
                    ComplaintReplyLimit limit = strategy.getReplyLimit(platform);
                    if (limit != null) {
                        result.setReplyMaxLength(limit.maxContentLength());
                        result.setReplyMaxImages(limit.maxImages());
                    }
                });
    }

    /// 回填关联交易金额: 投诉涉及金额多为通道申请退款金额(其他类型投诉为空), 关联交易金额恒可从支付单取得
    private void fillTradeAmount(List<ComplaintResult> results) {
        List<String> tradeNos = results.stream()
                .map(ComplaintResult::getTradeNo)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .toList();
        if (tradeNos.isEmpty()) {
            return;
        }
        Map<String, Long> amountMap = payTradeManager.findByTradeNos(tradeNos).stream()
                .filter(trade -> trade.getAmount() != null)
                .collect(Collectors.toMap(PayTrade::getTradeNo, PayTrade::getAmount, (a, b) -> a));
        results.forEach(result -> {
            if (StrUtil.isNotBlank(result.getTradeNo())) {
                result.setTradeAmount(amountMap.get(result.getTradeNo()));
            }
        });
    }

    // ==================== 处理动作 ====================

    /// 回复留言: 通道回复成功后落本地协商记录并翻转状态
    ///
    /// 通道调用在事务外; 成功后再经 [ComplaintSyncTxService#saveReply] 短事务落本地。
    public void reply(Long id, String content, List<String> imageTokens) {
        PayComplaint complaint = findByIdEntity(id);
        if (ComplaintStatusEnum.FINISHED.getCode().equals(complaint.getStatus())) {
            // 已完结投诉不可再回复
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.alreadyFinished");
        }
        AbsComplaintStrategy strategy = ComplaintStrategyFactory.create(complaint.getChannel());
        ComplaintPlatformEnum platform = requirePlatform(complaint);
        if (!strategy.hasAbility(platform, ComplaintAbility.REPLY)) {
            // 不支持的能力: {0}
            throw new UnsupportedAbilityException("pay.error.unsupportedAbilityWithDetail", complaint.getChannel());
        }
        if (aggregated(complaint.getChannel())) {
            replyWithConfirmation(complaint, strategy, content, imageTokens);
            return;
        }
        // 回复幂等: 同内容(含图片凭证) 60 秒内重复提交直接按成功返回, 避免连点/重试产生重复留言
        String dedupeKey = "reply:" + id + ":" + DigestUtil.md5Hex(StrUtil.nullToEmpty(content)
                + "|" + (imageTokens == null ? "" : String.join(",", imageTokens)));
        if (!complaintSyncGuard.tryMarkOnce(dedupeKey, REPLY_DEDUPE_TTL)) {
            log.info("投诉回复重复提交, 幂等跳过: complaintId={}", id);
            return;
        }
        // 先调通道(事务外), 成功后再落本地
        try {
            this.checkFeedbackRateLimit(complaint.getChannelMchNo());
        } catch (RuntimeException e) {
            // 限流拒绝未触达通道, 释放幂等键允许稍后重试
            complaintSyncGuard.clearOnce(dedupeKey);
            throw e;
        }
        try {
            strategy.doReply(new ReplyContext()
                    .setComplaint(complaint)
                    .setContent(content)
                    .setImageIds(imageTokens));
        } catch (ComplaintRateLimitException e) {
            complaintSyncGuard.clearOnce(dedupeKey);
            complaintSyncGuard.recordRateLimit(ComplaintApiScopeEnum.FEEDBACK, complaint.getChannelMchNo());
            throw e;
        } catch (RuntimeException e) {
            // 通道失败释放幂等键, 允许修正后立即重试
            complaintSyncGuard.clearOnce(dedupeKey);
            throw e;
        }
        complaintSyncGuard.resetRateLimit(ComplaintApiScopeEnum.FEEDBACK, complaint.getChannelMchNo());
        UserDetail user = SecurityUtil.getCurrentUser().orElse(null);
        complaintSyncTxService.saveReply(complaint.getId(), content, imageTokens,
                user == null ? null : user.getId(), user == null ? null : user.getName(),
                this.currentReplyDirection());
    }

    /// 聚合通道无幂等请求号，无法判明结果时只查协商记录，不重复下发回复。
    private void replyWithConfirmation(PayComplaint complaint, AbsComplaintStrategy strategy, String content,
                                       List<String> imageTokens) {
        this.checkFeedbackRateLimit(complaint.getChannelMchNo());
        String key = "reply-pending:" + complaint.getId() + ":" + DigestUtil.sha256Hex(StrUtil.nullToEmpty(content));
        if (!complaintSyncGuard.markAlertOnce(key, Duration.ofHours(24))) {
            // 同内容回复仍在确认，请先查看通道协商记录
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.complaintExtension.replyPending");
        }
        OffsetDateTime sentAfter = OffsetDateTime.now().withNano(0);
        try {
            strategy.doReply(new ReplyContext().setComplaint(complaint).setContent(content).setImageIds(imageTokens));
        } catch (ComplaintRateLimitException e) {
            complaintSyncGuard.clearOnce(key);
            complaintSyncGuard.recordRateLimit(ComplaintApiScopeEnum.FEEDBACK, complaint.getChannelMchNo());
            throw e;
        } catch (ComplaintWriteUncertainException e) {
            var refreshed = queryAfterWrite(complaint, strategy);
            if (refreshed == null || refreshed.getNegos() == null || refreshed.getNegos().stream().noneMatch(note ->
                    ("merchant".equals(note.getDirection()) || "platform".equals(note.getDirection()))
                            && Objects.equals(content, note.getContent()) && note.getNegoTime() != null
                            && note.getNegoTime().isAfter(sentAfter))) {
                // 回复结果待确认，保留防重标记
                throw new BizInfoException(CommonCode.FAIL_CODE, "pay.complaintExtension.replyPending");
            }
            saveConfirmed(complaint, refreshed);
            complaintSyncGuard.shortenOnce(key, REPLY_DEDUPE_TTL);
            return;
        } catch (RuntimeException e) {
            complaintSyncGuard.clearOnce(key);
            throw e;
        }
        UserDetail user = SecurityUtil.getCurrentUser().orElse(null);
        complaintSyncTxService.saveReply(complaint.getId(), content, imageTokens,
                user == null ? null : user.getId(), user == null ? null : user.getName(), currentReplyDirection());
        complaintSyncGuard.resetRateLimit(ComplaintApiScopeEnum.FEEDBACK, complaint.getChannelMchNo());
        complaintSyncGuard.shortenOnce(key, REPLY_DEDUPE_TTL);
    }

    /// 仅接受同平台、同工单号的通道回执。查询失败保留原状态，后续由正常同步继续核实。
    private ComplaintSyncBo queryAfterWrite(PayComplaint complaint, AbsComplaintStrategy strategy) {
        try {
            var row = strategy.doSyncOne(new SingleComplaintContext().setMchNo(complaint.getMchNo())
                    .setChannelMchNo(complaint.getChannelMchNo()).setProduct(complaint.getProduct())
                    .setPlatform(complaint.getPlatform()).setChannelComplaintId(complaint.getChannelComplaintId()));
            return row != null && Objects.equals(row.getPlatform(), complaint.getPlatform())
                    && Objects.equals(row.getChannelComplaintId(), complaint.getChannelComplaintId()) ? row : null;
        } catch (RuntimeException e) {
            log.warn("投诉处理结果暂未确认: complaintId={}, error={}", complaint.getId(), e.getClass().getSimpleName());
            return null;
        }
    }

    private void saveConfirmed(PayComplaint complaint, ComplaintSyncBo refreshed) {
        complaintSyncTxService.saveOrUpdateSync(complaint.getMchNo(), complaint.getChannel(),
                complaint.getChannelMchNo(), complaint.getProduct(), refreshed);
        complaintSyncGuard.resetRateLimit(ComplaintApiScopeEnum.FEEDBACK, complaint.getChannelMchNo());
    }

    /// 当前操作人的回复方向: 商户端记为商户回复, 运营端/其他记为平台回复
    private String currentReplyDirection() {
        UserDetail user = SecurityUtil.getCurrentUser().orElse(null);
        if (user != null && ClientEnum.MERCHANT.getCode().equals(user.getClientCode())) {
            return ComplaintNegoDirectionEnum.MERCHANT.getCode();
        }
        return ComplaintNegoDirectionEnum.PLATFORM.getCode();
    }

    /// 反馈完结: 已完结幂等返回, 通道完结成功后落本地终态
    ///
    /// 通道调用在事务外; 成功后再经 [ComplaintSyncTxService#markFinished] 短事务落本地。
    public void finish(Long id) {
        this.finish(id, null, null);
    }

    /// 反馈完结(带通道附加参数: 支付宝结果码与完结说明)
    ///
    /// 完结前置约束由通道策略声明(如微信需先回复), 附加参数校验同样交由策略
    /// (支付宝结果码必填且部分结果码必须填写说明)。
    public void finish(Long id, String resultCode, String content) {
        PayComplaint complaint = findByIdEntity(id);
        if (ComplaintStatusEnum.FINISHED.getCode().equals(complaint.getStatus())) {
            return;
        }
        AbsComplaintStrategy strategy = ComplaintStrategyFactory.create(complaint.getChannel());
        ComplaintPlatformEnum platform = requirePlatform(complaint);
        if (!strategy.hasAbility(platform, ComplaintAbility.FINISH)) {
            // 不支持的能力: {0}
            throw new UnsupportedAbilityException("pay.error.unsupportedAbilityWithDetail", complaint.getChannel());
        }
        // 完结前置约束(如未回复不可完结)
        String blockReasonKey = strategy.finishBlockReason(platform, complaint.getStatus(),
                complaint.getComplaintType());
        if (StrUtil.isNotBlank(blockReasonKey)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, blockReasonKey);
        }
        // 通道附加参数校验(如支付宝结果码与说明)
        strategy.validateFinish(platform, resultCode, content);
        if (aggregated(complaint.getChannel())) {
            finishWithConfirmation(complaint, strategy, resultCode, content);
            return;
        }
        // 先调通道(事务外), 成功后再落本地
        this.checkFeedbackRateLimit(complaint.getChannelMchNo());
        try {
            strategy.doFinish(new FinishContext()
                    .setComplaint(complaint)
                    .setResultCode(resultCode)
                    .setContent(content));
        } catch (ComplaintRateLimitException e) {
            complaintSyncGuard.recordRateLimit(ComplaintApiScopeEnum.FEEDBACK, complaint.getChannelMchNo());
            throw e;
        }
        complaintSyncGuard.resetRateLimit(ComplaintApiScopeEnum.FEEDBACK, complaint.getChannelMchNo());
        complaintSyncTxService.markFinished(complaint.getId());
    }

    /// 汇付和易宝的完结请求受理后必须回查到终态。重复点击只回查，不重发。
    private void finishWithConfirmation(PayComplaint complaint, AbsComplaintStrategy strategy,
                                        String resultCode, String content) {
        checkFeedbackRateLimit(complaint.getChannelMchNo());
        String key = "finish-pending:" + complaint.getId();
        if (complaintSyncGuard.markAlertOnce(key, Duration.ofHours(24))) {
            try {
                strategy.doFinish(new FinishContext().setComplaint(complaint)
                        .setResultCode(resultCode).setContent(content));
            } catch (ComplaintRateLimitException e) {
                complaintSyncGuard.clearOnce(key);
                complaintSyncGuard.recordRateLimit(ComplaintApiScopeEnum.FEEDBACK, complaint.getChannelMchNo());
                throw e;
            } catch (ComplaintWriteUncertainException e) {
                log.warn("投诉完结请求结果待确认: complaintId={}", complaint.getId());
            } catch (RuntimeException e) {
                complaintSyncGuard.clearOnce(key);
                throw e;
            }
        }
        var refreshed = queryAfterWrite(complaint, strategy);
        if (refreshed == null || !ComplaintStatusEnum.FINISHED.getCode().equals(refreshed.getStatus())) {
            // 完结结果待确认，工单将继续同步
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.complaintExtension.finishPending");
        }
        saveConfirmed(complaint, refreshed);
        complaintSyncGuard.clearOnce(key);
    }

    /// 反馈动作限流防护: 冷却中或分钟超限直接以友好文案拒绝, 不调用通道
    private void checkFeedbackRateLimit(String channelMchNo) {
        if (complaintSyncGuard.cooldownRemainingSeconds(
                ComplaintApiScopeEnum.FEEDBACK, channelMchNo).isPresent()) {
            throw new ComplaintRateLimitException(ComplaintApiScopeEnum.FEEDBACK);
        }
        if (!complaintSyncGuard.tryAcquire(ComplaintApiScopeEnum.FEEDBACK, channelMchNo)) {
            throw new ComplaintRateLimitException(ComplaintApiScopeEnum.FEEDBACK);
        }
    }

    /// 上传处理凭证图片(返回通道侧凭证 ID, 回复时引用)
    public String uploadImage(Long complaintId, String fileName, String fileBase64) {
        PayComplaint complaint = findByIdEntity(complaintId);
        AbsComplaintStrategy strategy = ComplaintStrategyFactory.create(complaint.getChannel());
        ComplaintPlatformEnum platform = requirePlatform(complaint);
        if (!strategy.hasAbility(platform, ComplaintAbility.UPLOAD)) {
            // 不支持的能力: {0}
            throw new UnsupportedAbilityException("pay.error.unsupportedAbilityWithDetail", complaint.getChannel());
        }
        String imageToken = strategy.doUploadImage(new UploadImageContext()
                .setMchNo(complaint.getMchNo())
                .setChannelMchNo(complaint.getChannelMchNo())
                .setProduct(complaint.getProduct())
                .setFileName(fileName)
                .setFileBase64(fileBase64));
        if (StrUtil.isBlank(imageToken)) {
            // 投诉凭证参数无效(通道未返回可用凭证)
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.uploadImageInvalid");
        }
        return imageToken;
    }

    /// 代理下载用户投诉图片(临时 media_id, 前端不可直连渠道)
    public byte[] downloadImage(Long complaintId, String mediaId) {
        PayComplaint complaint = findByIdEntity(complaintId);
        AbsComplaintStrategy strategy = ComplaintStrategyFactory.create(complaint.getChannel());
        ComplaintPlatformEnum platform = requirePlatform(complaint);
        if (!strategy.hasAbility(platform, ComplaintAbility.IMAGE)) {
            // 不支持的能力: {0}
            throw new UnsupportedAbilityException("pay.error.unsupportedAbilityWithDetail", complaint.getChannel());
        }
        return strategy.doDownloadImage(new DownloadImageContext()
                .setComplaint(complaint)
                .setMediaId(mediaId));
    }

    /// 解析投诉单所属投诉平台(历史脏数据兜底, 缺失时抛明确业务异常)
    private ComplaintPlatformEnum requirePlatform(PayComplaint complaint) {
        ComplaintPlatformEnum platform = ComplaintPlatformEnum.findByCodeOrNull(complaint.getPlatform());
        if (platform == null) {
            // 通用: 未知类型: {0}
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.common.enumUnknown", complaint.getPlatform());
        }
        return platform;
    }

    // ==================== 同步与扫描 ====================

    /// 超时扫描: 处理时限已过且未完结的投诉置超时标记(运营端列表预警)
    public void scanAndMarkOverdue() {
        List<PayComplaint> hits = payComplaintManager.scanAndMarkOverdue(OffsetDateTime.now());
        for (PayComplaint complaint : hits) {
            log.warn("投诉单已超时未处理: complaintNo={}, channel={}, platform={}, mchNo={}, deadline={}",
                    complaint.getComplaintNo(), complaint.getChannel(), complaint.getPlatform(),
                    complaint.getMchNo(), complaint.getDeadline());
        }
    }

    /// 时效扫描(首响超时 / 完结超时 / 首响临期 / 完结临期), 由定时任务调度
    ///
    /// 超时只在状态翻转时通知一次(数据库标记兜底); 临期由 Redis 一次性键去重,
    /// Redis 异常时跳过临期提醒, 避免每轮扫描重复轰炸。
    public ComplaintDeadlineScanResult scanDeadlines() {
        OffsetDateTime now = OffsetDateTime.now();
        int firstReplyOverdue = 0;
        int finishOverdue = 0;
        int nearExpiry = 0;
        // 首响超时
        for (PayComplaint complaint : payComplaintManager.findFirstReplyOverdue(now)) {
            complaint.setFirstReplyOverdue(true);
            payComplaintManager.updateById(complaint);
            complaintEventNotifier.overdue(complaint, true);
            firstReplyOverdue++;
            log.warn("投诉单首响已超时: complaintNo={}, deadline={}",
                    complaint.getComplaintNo(), complaint.getFirstReplyDeadline());
        }
        // 完结超时
        for (PayComplaint complaint : payComplaintManager.scanAndMarkOverdue(now)) {
            complaintEventNotifier.overdue(complaint, false);
            finishOverdue++;
        }
        // 临期提醒(首响 + 完结)
        OffsetDateTime until = now.plus(platformConfigProperties.getComplaintNearExpiryWindow());
        Duration ttl = platformConfigProperties.getComplaintNearExpiryWindow().plusHours(1);
        for (PayComplaint complaint : payComplaintManager.findNearFirstReply(now, until)) {
            if (complaintSyncGuard.markAlertOnce("near:reply:" + complaint.getId(), ttl)) {
                complaintEventNotifier.nearDeadline(complaint, true, complaint.getFirstReplyDeadline());
                nearExpiry++;
            }
        }
        for (PayComplaint complaint : payComplaintManager.findNearFinish(now, until)) {
            if (complaintSyncGuard.markAlertOnce("near:finish:" + complaint.getId(), ttl)) {
                complaintEventNotifier.nearDeadline(complaint, false, complaint.getDeadline());
                nearExpiry++;
            }
        }
        return new ComplaintDeadlineScanResult(firstReplyOverdue, finishOverdue, nearExpiry);
    }

    /// 时效扫描结果(首响超时/完结超时/临期提醒数量)
    public record ComplaintDeadlineScanResult(int firstReplyOverdue, int finishOverdue, int nearExpiry) {
    }

    /// 工作台待办汇总(租户内, 商户端)
    public ComplaintTodoSummaryResult todoSummary() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime until = now.plus(platformConfigProperties.getComplaintNearExpiryWindow());
        return new ComplaintTodoSummaryResult()
                .setPendingCount(payComplaintManager.countPending())
                .setNearExpiryCount(payComplaintManager.countNear(now, until))
                .setOverdueCount(payComplaintManager.countOverdue())
                .setAbnormalPendingCount(abnormalOrderManager.countPending());
    }

    /// 工作台待办汇总(跨租户, 运营端)
    public ComplaintTodoSummaryResult todoSummaryNotTenant() {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime until = now.plus(platformConfigProperties.getComplaintNearExpiryWindow());
        return new ComplaintTodoSummaryResult()
                .setPendingCount(payComplaintManager.countPendingNotTenant())
                .setNearExpiryCount(payComplaintManager.countNearNotTenant(now, until))
                .setOverdueCount(payComplaintManager.countOverdueNotTenant())
                .setAbnormalPendingCount(abnormalOrderManager.countPendingNotTenant());
    }

    /// 同步指定渠道商户的投诉增量(轮询任务与手动触发共用)
    ///
    /// 通道拉取在事务外, 单条落库委托 [ComplaintSyncTxService#saveOrUpdateSync] 独立短事务;
    /// 单条失败不阻断整批(幂等键保证下轮重试不重复)。
    ///
    /// @return 本次新增/更新的投诉单数量
    public int syncComplaints(String mchNo, String channelMchNo, String product, String channel,
                              OffsetDateTime start, OffsetDateTime end, boolean withNegos) {
        AbsComplaintStrategy strategy = ComplaintStrategyFactory.create(channel);
        ComplaintSyncContext syncContext = new ComplaintSyncContext()
                .setMchNo(mchNo)
                .setChannelMchNo(channelMchNo)
                .setProduct(product)
                .setStartTime(start)
                .setEndTime(end)
                .setWithNegos(withNegos);
        if (aggregated(channel)) {
            return syncPlatforms(channel, strategy, syncContext);
        }
        List<ComplaintSyncBo> list = strategy.doSyncList(syncContext);
        int count = 0;
        for (ComplaintSyncBo bo : list) {
            try {
                complaintSyncTxService.saveOrUpdateSync(mchNo, channel, channelMchNo, product, bo);
                count++;
            } catch (Exception e) {
                // 单条失败不阻断整批(幂等键保证下轮重试不重复)
                log.warn("投诉单落库跳过: channel={}, platform={}, channelComplaintId={}",
                        channel, bo.getPlatform(), bo.getChannelComplaintId(), e);
            }
        }
        return count;
    }

    private boolean aggregated(String channel) {
        return ChannelEnum.HUIFU.getCode().equals(channel) || ChannelEnum.YEE_PAY.getCode().equals(channel);
    }

    /// 逐条保存已校验的工单，单平台、单页或协商记录异常不回滚之前已保存的工单。
    private int syncPlatforms(String channel, AbsComplaintStrategy strategy, ComplaintSyncContext context) {
        var failures = new LinkedHashSet<String>();
        int[] saved = {0};
        boolean successfulPlatform = false;
        for (ComplaintPlatformEnum platform : strategy.getPlatforms()) {
            String prefix = platform.getCode() + " ";
            int previousFailures = failures.size();
            Consumer<ComplaintSyncBo> save = row -> {
                if (row == null || !platform.getCode().equals(row.getPlatform())) {
                    // 工单归属或报文校验失败
                    failures.add(prefix + I18nUtil.get("pay.complaintExtension.owner"));
                    return;
                }
                try {
                    complaintSyncTxService.saveOrUpdateSync(context.getMchNo(), channel, context.getChannelMchNo(),
                            context.getProduct(), row);
                    saved[0]++;
                } catch (RuntimeException e) {
                    log.warn("投诉单保存失败: channel={}, platform={}, complaintId={}",
                            channel, platform.getCode(), row.getChannelComplaintId(), e);
                    // 单条工单保存失败
                    failures.add(prefix + I18nUtil.get("pay.complaintExtension.save"));
                }
            };
            try {
                context.setPlatform(platform.getCode()).setResultConsumer(save)
                        .setFailureConsumer(reason -> failures.add(prefix + I18nUtil.get(reason)));
                strategy.doSyncList(context).forEach(save);
                successfulPlatform |= previousFailures == failures.size();
            } catch (RuntimeException e) {
                log.warn("投诉平台同步失败: channel={}, platform={}", channel, platform.getCode(), e);
                // 平台查询失败，继续同步其他平台
                failures.add(prefix + I18nUtil.get("pay.complaintExtension.query"));
            }
        }
        if (!failures.isEmpty()) {
            throw new ComplaintBatchSyncException(saved[0], successfulPlatform, String.join(", ", failures));
        }
        return saved[0];
    }

    /// 单笔同步刷新(两端详情页手动触发)
    ///
    /// 按投诉单回查通道单笔并幂等落库, 覆盖列表时间窗与未完结刷新都覆盖不到的场景:
    /// 7 天窗口外的老投诉、已完结单的状态变更、微信临时图片过期后的资源重取。
    /// 复用 DETAIL 接口的冷却与分钟限流; 通道调用在事务外, 落库经
    /// [ComplaintSyncTxService#saveOrUpdateSync] 独立短事务。
    ///
    /// @param id 投诉单ID
    /// @return 刷新后的投诉单详情(含能力集)
    public ComplaintResult syncOneById(Long id) {
        PayComplaint complaint = findByIdEntity(id);
        AbsComplaintStrategy strategy = ComplaintStrategyFactory.create(complaint.getChannel());
        ComplaintPlatformEnum platform = requirePlatform(complaint);
        if (!strategy.hasAbility(platform, ComplaintAbility.SYNC_ONE)) {
            // 不支持的能力: {0}
            throw new UnsupportedAbilityException("pay.error.unsupportedAbilityWithDetail", complaint.getChannel());
        }
        String channelMchNo = complaint.getChannelMchNo();
        // 详情接口冷却中直接拒绝, 与同步台账的冷却口径一致
        if (complaintSyncGuard.cooldownRemainingSeconds(
                ComplaintApiScopeEnum.DETAIL, channelMchNo).isPresent()) {
            throw new ComplaintRateLimitException(ComplaintApiScopeEnum.DETAIL);
        }
        if (!complaintSyncGuard.tryAcquire(ComplaintApiScopeEnum.DETAIL, channelMchNo)) {
            throw new ComplaintRateLimitException(ComplaintApiScopeEnum.DETAIL);
        }
        boolean saved;
        try {
            saved = this.syncOne(complaint.getMchNo(), channelMchNo, complaint.getProduct(),
                    complaint.getChannel(), platform.getCode(), complaint.getChannelComplaintId());
        } catch (ComplaintRateLimitException e) {
            complaintSyncGuard.recordRateLimit(ComplaintApiScopeEnum.DETAIL, channelMchNo);
            throw e;
        }
        complaintSyncGuard.resetRateLimit(ComplaintApiScopeEnum.DETAIL, channelMchNo);
        if (!saved) {
            // 通道侧投诉单不存在或已删除
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.complaint.channelSideNotFound");
        }
        return this.findById(id);
    }

    /// 同步单笔投诉(投诉回调与未完结单刷新共用)
    ///
    /// 通道回查在事务外, 落库委托 [ComplaintSyncTxService#saveOrUpdateSync] 独立短事务;
    /// 通道未实现单笔能力时短路返回 false, 批量刷新场景不视为失败。
    ///
    /// @param mchNo             商户号
    /// @param channelMchNo      渠道商户号
    /// @param product           支付产品
    /// @param channel           支付通道
    /// @param platformCode      投诉平台编码
    /// @param channelComplaintId 通道投诉单号
    /// @return 是否完成落库(通道侧已不存在或通道不支持时返回 false)
    public boolean syncOne(String mchNo, String channelMchNo, String product, String channel,
                           String platformCode, String channelComplaintId) {
        ComplaintPlatformEnum platform = ComplaintPlatformEnum.findByCodeOrNull(platformCode);
        if (platform == null) {
            // 通用: 未知类型: {0}
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.common.enumUnknown", platformCode);
        }
        AbsComplaintStrategy strategy = ComplaintStrategyFactory.create(channel);
        if (!strategy.hasAbility(platform, ComplaintAbility.SYNC_ONE)) {
            log.debug("通道未实现单笔投诉回查: channel={}, platform={}", channel, platformCode);
            return false;
        }
        ComplaintSyncBo bo = strategy.doSyncOne(new SingleComplaintContext()
                .setMchNo(mchNo)
                .setChannelMchNo(channelMchNo)
                .setProduct(product)
                .setPlatform(platform.getCode())
                .setChannelComplaintId(channelComplaintId));
        if (bo == null) {
            return false;
        }
        // 策略未回填平台时按上下文兜底, 保证幂等键完整
        if (StrUtil.isBlank(bo.getPlatform())) {
            bo.setPlatform(platform.getCode());
        }
        complaintSyncTxService.saveOrUpdateSync(mchNo, channel, channelMchNo, product, bo);
        return true;
    }
}
