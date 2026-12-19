package cn.daxpay.open.platform.system.param.job;

import lombok.Data;

import java.time.OffsetDateTime;

/// # 定时任务历史查询
@Data
public class JobRunQuery {
    private String jobCode;
    private String node;
    private String status;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
}
