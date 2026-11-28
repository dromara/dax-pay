package cn.daxpay.open.payment.trade.alloc.auto.service;

import cn.daxpay.open.payment.trade.alloc.auto.convert.AllocAutoTaskConvert;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoRuleManager;
import cn.daxpay.open.payment.trade.alloc.auto.dao.AllocAutoTaskManager;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoRule;
import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoTask;
import cn.daxpay.open.payment.trade.alloc.auto.enums.AllocAutoTaskStatusEnum;
import cn.daxpay.open.payment.trade.alloc.auto.mq.AllocAutoProducer;
import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoTaskQuery;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoTaskResult;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 自动分账任务服务
///
/// 面向运营端/商户端的任务台账与人工重新执行:
/// - 分页/详情只读, 商户端强制登录商户号(参数不参与, 防越权);
/// - 重新执行仅允许 skipped/failed, 条件更新置回 pending 并即时投递延迟消息,
///   并发点击时只有一次能推进成功(后到者按"当前状态不可重新执行"提示)。
///
/// 重新执行方法不加事务: 条件更新为单语句自动提交, 提交后再投消息,
/// 避免消息早于提交到达消费端读到旧状态而直接返回。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocAutoTaskService {

    private final AllocAutoTaskManager allocAutoTaskManager;
    private final AllocAutoRuleManager allocAutoRuleManager;
    private final AllocAutoProducer allocAutoProducer;

    // ===== 查询 =====

    /// 分页(运营端, 可按 mchNo/tradeNo/channelMchNo/status/appId 筛选)
    public PageResult<AllocAutoTaskResult> pageForAdmin(PageParam pageParam, AllocAutoTaskQuery query) {
        return this.page(pageParam, query, null);
    }

    /// 分页(商户端, 强制登录商户号)
    public PageResult<AllocAutoTaskResult> pageForMerchant(PageParam pageParam, String mchNo, AllocAutoTaskQuery query) {
        return this.page(pageParam, query, mchNo);
    }

    // ===== 人工重新执行 =====

    /// 重新执行(仅跳过/失败可重试)
    ///
    /// 置回待执行(计划时间取当前、清空原因、执行次数归零)后即时投递 0 秒延迟消息,
    /// 实际执行仍由消费侧 pending → processing 抢占推进。
    public void retry(Long id, String mchNo) {
        AllocAutoTask task = this.requireTask(id, mchNo);
        if (!Objects.equals(task.getStatus(), AllocAutoTaskStatusEnum.SKIPPED.getCode())
                && !Objects.equals(task.getStatus(), AllocAutoTaskStatusEnum.FAILED.getCode())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.autoTaskRetryNotAllowed");
        }
        // 条件更新保证并发安全: 两次点击同时通过上面的预检时, 只有一次能命中 skipped/failed
        if (!allocAutoTaskManager.casToRetry(id)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.autoTaskRetryNotAllowed");
        }
        // 条件更新已自动提交, 此处投递不会早于提交到达消费端
        allocAutoProducer.sendDelay(task.getTradeNo(), 0);
        log.info("自动分账任务人工重新执行: id={}, tradeNo={}", id, task.getTradeNo());
    }

    // ===== 内部方法 =====

    /// 分页公共实现(forcedMchNo 非空时强制覆盖查询商户号, 商户端隔离)
    private PageResult<AllocAutoTaskResult> page(PageParam pageParam, AllocAutoTaskQuery query, String forcedMchNo) {
        if (forcedMchNo != null) {
            query.setMchNo(forcedMchNo);
        }
        // 前端分页口径为 pageNo/pageSize, 与本平台 PageParam(current/size) 并存: 显式传入时以入参为准
        if (query.getPageNo() != null) {
            pageParam.setCurrent(query.getPageNo());
        }
        if (query.getPageSize() != null) {
            pageParam.setSize(query.getPageSize());
        }
        // 应用号不是任务表字段: 按规则回查换算成 rule_id 集合; 无匹配规则直接返空页
        List<Long> ruleIds = null;
        if (StrUtil.isNotBlank(query.getAppId())) {
            ruleIds = allocAutoRuleManager.findAllByFields(AllocAutoRule::getAppId, List.of(query.getAppId()))
                    .stream().map(AllocAutoRule::getId).toList();
            if (ruleIds.isEmpty()) {
                return new PageResult<AllocAutoTaskResult>()
                        .setRecords(List.of())
                        .setTotal(0L)
                        .setSize(pageParam.getSize())
                        .setCurrent(pageParam.getCurrent());
            }
        }
        Page<AllocAutoTask> page = allocAutoTaskManager.page(pageParam, query, ruleIds);
        return new PageResult<AllocAutoTaskResult>()
                .setRecords(this.toResults(page.getRecords()))
                .setTotal(page.getTotal())
                .setSize(page.getSize())
                .setCurrent(page.getCurrent());
    }

    /// 结果装配(应用号按 rule_id 批量回查规则, 状态名取枚举国际化名称; 规则已删/未知状态为空)
    private List<AllocAutoTaskResult> toResults(List<AllocAutoTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return List.of();
        }
        List<Long> ruleIds = tasks.stream().map(AllocAutoTask::getRuleId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, AllocAutoRule> ruleMap = ruleIds.isEmpty()
                ? Map.of()
                : allocAutoRuleManager.findAllByIds(ruleIds).stream()
                        .collect(Collectors.toMap(AllocAutoRule::getId, Function.identity(), (a, b) -> a));
        return tasks.stream().map(task -> {
            AllocAutoTaskResult result = AllocAutoTaskConvert.CONVERT.toResult(task);
            Optional.ofNullable(ruleMap.get(task.getRuleId())).ifPresent(rule -> result.setAppId(rule.getAppId()));
            result.setStatusName(this.resolveStatusName(task.getStatus()));
            return result;
        }).collect(Collectors.toList());
    }

    /// 状态码 → 国际化名称(未知状态返回 null, 不阻断分页)
    private String resolveStatusName(String code) {
        AllocAutoTaskStatusEnum statusEnum = AllocAutoTaskStatusEnum.findByCodeOrNull(code);
        return Objects.isNull(statusEnum) ? null : I18nUtil.getEnumName(statusEnum);
    }

    /// 按主键取任务并校验商户归属(mchNo 为 null 表示运营端不限商户)
    private AllocAutoTask requireTask(Long id, String mchNo) {
        AllocAutoTask task = allocAutoTaskManager.findById(id)
                .orElseThrow(() -> new DataNotExistException("pay.error.alloc.autoTaskNotFound"));
        if (mchNo != null && !Objects.equals(task.getMchNo(), mchNo)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.autoTaskNotFound");
        }
        return task;
    }
}
