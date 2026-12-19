package cn.daxpay.open.platform.system.controller.job;

import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.system.param.job.JobRunQuery;
import cn.daxpay.open.platform.system.result.job.JobMonitorResult;
import cn.daxpay.open.platform.system.result.job.JobRunResult;
import cn.daxpay.open.platform.system.service.job.JobMonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 运营端任务中心
@Tag(name = "任务中心")
@RestController
@RequiredArgsConstructor
@PermCode(menuCode = PermCodes.System.Job.MENU)
@RequestMapping("/system/job")
public class JobMonitorController {

    private final JobMonitorService monitor;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "任务运行概况")
    @GetMapping("/list")
    public Result<List<JobMonitorResult>> list() {
        return Res.ok(monitor.list());
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分页查询定时任务运行记录")
    @GetMapping("/run-page")
    public Result<PageResult<JobRunResult>> page(PageParam page, JobRunQuery query) {
        return Res.ok(monitor.page(page, query));
    }
}
