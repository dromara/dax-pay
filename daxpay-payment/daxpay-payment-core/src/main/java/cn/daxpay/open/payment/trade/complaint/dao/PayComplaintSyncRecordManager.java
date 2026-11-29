package cn.daxpay.open.payment.trade.complaint.dao;

import cn.daxpay.open.payment.trade.complaint.entity.PayComplaintSyncRecord;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.List;

/// # 投诉同步明细管理器
///
@Repository
public class PayComplaintSyncRecordManager extends BaseManager<PayComplaintSyncRecordMapper, PayComplaintSyncRecord> {

    /// 按任务ID查询明细, 按主键升序(即执行顺序)
    public List<PayComplaintSyncRecord> findByTaskId(Long taskId) {
        return lambdaQuery()
                .eq(PayComplaintSyncRecord::getTaskId, taskId)
                .orderByAsc(PayComplaintSyncRecord::getId)
                .list();
    }
}
