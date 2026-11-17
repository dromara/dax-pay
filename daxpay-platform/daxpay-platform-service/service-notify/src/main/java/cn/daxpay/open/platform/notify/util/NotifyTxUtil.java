package cn.daxpay.open.platform.notify.util;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/// 通知事务工具
///
/// 与 payment-core 的 NoticeTxUtil 同构但**刻意不复用**: 本类位于 platform 层,
/// 复用 payment 域工具会让 platform 反向依赖 payment, 破坏分层依赖方向.
@Slf4j
@UtilityClass
public class NotifyTxUtil {

    /// 在事务提交后执行(无事务时立即执行), 异常自吞仅记日志不反压业务
    public void afterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            runSafely(action);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                runSafely(action);
            }
        });
    }

    /// 执行回调, 异常不外抛
    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            log.error("通知事务回调执行失败", e);
        }
    }
}
