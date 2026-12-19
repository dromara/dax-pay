package cn.daxpay.open.platform.system.service.job;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/// # 读取 Spring 已登记的任务，保留应用自身的开关、占位符与调度。这里不注册新触发器。
@Component
@RequiredArgsConstructor
public class JobCatalog implements SmartInitializingSingleton {

    /// 对锁在方法内显式获取的任务，仅补充诊断信息。实际执行回调负责记录。
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface ExplicitLock {
        String code();
        String lockAtMostFor();
    }

    private final ConfigurableListableBeanFactory beans;
    private volatile List<Definition> definitions = List.of();

    static String code(SchedulerLock lock) {
        String value = lock.name();
        return value.startsWith("lock:") ? value.substring(5) : value;
    }

    public List<Definition> definitions() {
        return definitions;
    }

    /// Spring 的 Task 已包装原始 Runnable。只读取实际装配的单例和公开调度注解，不解包私有实现。
    @Override
    public void afterSingletonsInstantiated() {
        if (beans.getBeanNamesForType(ScheduledAnnotationBeanPostProcessor.class, false, false).length == 0) {
            return;
        }
        Map<String, Definition> jobs = new TreeMap<>();
        for (String name : beans.getSingletonNames()) {
            Object bean = beans.getSingleton(name);
            if (bean == null) {
                continue;
            }
            Class<?> target = AopUtils.getTargetClass(bean);
            if (!target.getName().startsWith("cn.daxpay.open.")) {
                continue;
            }
            for (var method : target.getDeclaredMethods()) {
                var scheduled = method.getAnnotation(Scheduled.class);
                if (scheduled == null) {
                    continue;
                }
                var lock = method.getAnnotation(SchedulerLock.class);
                var explicit = method.getAnnotation(ExplicitLock.class);
                if (lock == null && explicit == null) {
                    continue;
                }
                String code = lock != null ? code(lock) : explicit.code();
                String lease = lock != null ? lock.lockAtMostFor() : explicit.lockAtMostFor();
                String schedule = beans.resolveEmbeddedValue(scheduled.cron());
                if (scheduled.fixedDelay() > 0) {
                    schedule = "fixedDelay=" + Duration.of(scheduled.fixedDelay(), scheduled.timeUnit().toChronoUnit());
                } else if (schedule == null || !CronExpression.isValidExpression(schedule)) {
                    // 包括显式停用的 cron。
                    continue;
                }
                jobs.put(code, new Definition(code, schedule, lease.isBlank() ? "5m" : lease));
            }
        }
        definitions = List.copyOf(jobs.values());
    }

    public record Definition(String jobCode, String schedule, String lockAtMostFor) {

        Duration lease() {
            return org.springframework.boot.convert.DurationStyle.detectAndParse(lockAtMostFor);
        }

        /// 三个周期内仍未成功才告警，最短宽限 30 分钟。
        Duration overdueThreshold(OffsetDateTime now) {
            Duration period;
            if (schedule.startsWith("fixedDelay=")) {
                period = Duration.parse(schedule.substring("fixedDelay=".length()));
            } else {
                var cron = CronExpression.parse(schedule);
                var first = cron.next(now.atZoneSameInstant(ZoneId.systemDefault()));
                var second = first == null ? null : cron.next(first);
                period = second == null ? Duration.ofMinutes(10) : Duration.between(first, second);
            }
            return period.multipliedBy(3).compareTo(Duration.ofMinutes(30)) > 0
                    ? period.multipliedBy(3) : Duration.ofMinutes(30);
        }
    }
}
