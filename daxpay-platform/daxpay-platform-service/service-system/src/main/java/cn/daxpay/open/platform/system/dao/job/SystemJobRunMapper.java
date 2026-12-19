package cn.daxpay.open.platform.system.dao.job;

import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import cn.daxpay.open.platform.system.entity.job.SystemJobRun;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.OffsetDateTime;
import java.util.List;

/// # 定时任务台账
@Mapper
public interface SystemJobRunMapper extends DaxJoinMapper<SystemJobRun> {

    /// 同一时刻的记录用主键稳定排序。
    @Select("SELECT DISTINCT ON (job_code) * FROM system_job_run ORDER BY job_code, start_time DESC, id DESC")
    List<SystemJobRun> latest();

    @Select("SELECT job_code, MAX(end_time) AS end_time FROM system_job_run WHERE status = 'success' GROUP BY job_code")
    List<SystemJobRun> lastSuccess();

    /// 检测全局调度恢复。只看共享台账的相邻运行间隔，单实例重启不重置全局健康窗口。
    @Select("""
            SELECT max(start_time) FROM (
                SELECT start_time, lag(start_time, 1, CAST(#{since} AS timestamptz))
                    OVER (ORDER BY start_time) AS previous_time
                FROM system_job_run WHERE start_time BETWEEN #{since} AND #{now}
            ) runs WHERE start_time - previous_time >= #{minutes} * interval '1 minute'
            """)
    OffsetDateTime latestRecovery(@Param("since") OffsetDateTime since, @Param("now") OffsetDateTime now,
                                  @Param("minutes") long minutes);

    @Select("SELECT * FROM system_job_run WHERE status = 'running' AND start_time < #{before}")
    List<SystemJobRun> runningBefore(@Param("before") OffsetDateTime before);

    /// 时间巡检与正常完成只允许一方收尾，避免迟到的回执覆盖已确认超时。
    @Update("""
            UPDATE system_job_run SET status = #{status}, end_time = #{endTime},
                   duration_ms = #{durationMs}, error_msg = #{errorMsg}
            WHERE id = #{id} AND status = 'running'
            """)
    int finish(SystemJobRun run);

    @Delete("""
            DELETE FROM system_job_run WHERE id IN (
                SELECT id FROM system_job_run WHERE start_time < #{before} AND status <> 'running'
                ORDER BY start_time LIMIT 1000
            )
            """)
    int deleteBatch(@Param("before") OffsetDateTime before);
}
