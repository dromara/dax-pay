package cn.daxpay.open.payment.trade.complaint.service;

import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintSyncRecordManager;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintSyncTaskManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncRecord;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncTask;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintSyncStatusEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

/// # 投诉同步台账写入事务服务
///
/// 独立 Bean 承载同步台账(任务/明细)的**短事务写入**, 与 [ComplaintSyncService] 的编排逻辑分离:
/// 编排侧逐商户 try/catch, 台账写入一律 REQUIRES_NEW, 保证单个商户失败或任务收尾异常
/// 不会回滚已落库的任务与明细行(否则失败原因随事务回滚一起丢失)。
///
/// 同类自调用不走 AOP, 本类方法只允许被 [ComplaintSyncService] 外部调用;
/// 类内 [ComplaintSyncRecordTxService#markSkipped] 转调 [#finishTask] 时事务由前者开启。
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintSyncRecordTxService {

    /// error_msg 列长度上限(varchar(500))
    private static final int ERROR_MSG_MAX_LENGTH = 500;

    private final PayComplaintSyncTaskManager payComplaintSyncTaskManager;
    private final PayComplaintSyncRecordManager payComplaintSyncRecordManager;

    /// 创建同步任务(一轮触发一条), 返回带主键的任务实体
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public PayComplaintSyncTask createTask(PayComplaintSyncTask task) {
        payComplaintSyncTaskManager.save(task);
        return task;
    }

    /// 落一条渠道商户明细(一轮 × 一个渠道商户一条)
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void saveRecord(PayComplaintSyncRecord record) {
        payComplaintSyncRecordManager.save(record);
    }

    /// 任务收尾: 写状态、汇总计数、结束时间与耗时
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void finishTask(Long taskId, String status, int totalCount, int successCount, int failCount,
                           int skipCount, int fetchedCount, int savedCount, Long costMs, String errorMsg) {
        PayComplaintSyncTask task = payComplaintSyncTaskManager.findById(taskId).orElse(null);
        if (task == null) {
            log.warn("投诉同步任务收尾失败, 任务不存在: taskId={}", taskId);
            return;
        }
        task.setStatus(status)
                .setTotalCount(totalCount)
                .setSuccessCount(successCount)
                .setFailCount(failCount)
                .setSkipCount(skipCount)
                .setFetchedCount(fetchedCount)
                .setSavedCount(savedCount)
                .setCostMs(costMs)
                .setEndTime(OffsetDateTime.now())
                .setErrorMsg(truncate(errorMsg));
        payComplaintSyncTaskManager.updateById(task);
    }

    /// 任务跳过收尾(锁冲突/无匹配商户): 计数全部为 0, 只记录原因
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void markSkipped(Long taskId, String reason) {
        finishTask(taskId, ComplaintSyncStatusEnum.SKIPPED.getCode(), 0, 0, 0, 0, 0, 0, 0L, reason);
    }

    /// 错误信息截断到列长度上限, 空白归一为 null
    private String truncate(String errorMsg) {
        if (errorMsg == null || errorMsg.isBlank()) {
            return null;
        }
        return errorMsg.length() <= ERROR_MSG_MAX_LENGTH
                ? errorMsg
                : errorMsg.substring(0, ERROR_MSG_MAX_LENGTH);
    }
}
