package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncTask;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintSyncTaskQuery;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

/// # 投诉同步任务管理器
///
/// 任务表无商户列隔离需求(单行即一轮同步), 不继承 MchBaseEntity, 跨租户读写无限制。
@Repository
public class PayComplaintSyncTaskManager extends BaseManager<PayComplaintSyncTaskMapper, PayComplaintSyncTask> {

    /// 分页查询(管理端), 默认按主键倒序(雪花顺序即创建顺序)
    public Page<PayComplaintSyncTask> page(PageParam pageParam, ComplaintSyncTaskQuery query) {
        Page<PayComplaintSyncTask> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<PayComplaintSyncTask> wrapper = QueryGenerator.generator(query);
        // 默认按创建顺序倒序
        wrapper.lambda().orderByDesc(PayComplaintSyncTask::getId);
        return this.page(mpPage, wrapper);
    }
}
