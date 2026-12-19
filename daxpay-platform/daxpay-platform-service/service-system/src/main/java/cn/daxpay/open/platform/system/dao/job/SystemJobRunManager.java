package cn.daxpay.open.platform.system.dao.job;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.system.entity.job.SystemJobRun;
import cn.daxpay.open.platform.system.param.job.JobRunQuery;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/// # 运行台账持久化
@Repository
public class SystemJobRunManager extends BaseManager<SystemJobRunMapper, SystemJobRun> {

    /// 与业务事务隔离，台账不可用时不污染业务事务。
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordStart(SystemJobRun run) {
        baseMapper.insert(run);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean recordFinish(SystemJobRun run) {
        return baseMapper.finish(run) == 1;
    }

    public Page<SystemJobRun> page(PageParam page, JobRunQuery query) {
        var filter = Wrappers.<SystemJobRun>lambdaQuery()
                .eq(StrUtil.isNotBlank(query.getJobCode()), SystemJobRun::getJobCode, query.getJobCode())
                .eq(StrUtil.isNotBlank(query.getStatus()), SystemJobRun::getStatus, query.getStatus())
                .like(StrUtil.isNotBlank(query.getNode()), SystemJobRun::getNode, query.getNode())
                .ge(query.getStartTime() != null, SystemJobRun::getStartTime, query.getStartTime())
                .le(query.getEndTime() != null, SystemJobRun::getStartTime, query.getEndTime())
                .orderByDesc(SystemJobRun::getStartTime, SystemJobRun::getId);
        return baseMapper.selectPage(MpUtil.getMpPage(page), filter);
    }
}
