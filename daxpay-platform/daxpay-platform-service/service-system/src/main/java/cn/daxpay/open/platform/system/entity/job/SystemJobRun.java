package cn.daxpay.open.platform.system.entity.job;

import cn.daxpay.open.platform.common.mybatisplus.base.MpIdEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.OffsetDateTime;

/// # 定时任务执行记录
///
/// 同一数据库内跨实例共享。任务名称和失败说明仅在展示时按语言解析。
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("system_job_run")
public class SystemJobRun extends MpIdEntity {

    private String jobCode;

    private String node;

    /// running 执行中，success 正常返回，failed 抛出异常，timeout 超过锁租期及宽限期。
    private String status;

    private OffsetDateTime startTime;

    private OffsetDateTime endTime;

    private Long durationMs;

    /// 仅保存错误分类及异常类型，不含异常原文、请求和堆栈。
    private String errorMsg;
}
