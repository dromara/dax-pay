package cn.daxpay.open.platform.system.service.job;

import cn.daxpay.open.platform.common.redis.configuration.ShedLockConfiguration;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/// # ShedLock 内层运行台账
///
/// 无锁的实例内日志刷盘与 SSE 心跳不进入平台任务台账。
@Aspect
@Component
@RequiredArgsConstructor
@Order(ShedLockConfiguration.LOCK_ORDER + 50)
public class JobRunAspect {

    private final JobRunRecorder recorder;

    @Around("@annotation(schedulerLock) && @annotation(org.springframework.scheduling.annotation.Scheduled)")
    public Object around(ProceedingJoinPoint joinPoint, SchedulerLock schedulerLock) throws Throwable {
        return recorder.record(JobCatalog.code(schedulerLock), joinPoint::proceed);
    }
}
