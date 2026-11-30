package cn.daxpay.open.payment.app.admin.service.trade;

import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoTaskQuery;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoTaskResult;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoTaskService;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/// # 小程序管理端-自动分账任务服务
///
/// 薄壳转发至 [AllocAutoTaskService], 仅做端侧入口隔离, 不承载业务逻辑。
/// 运营端不装载商户上下文, 商户号由调用方固定传 null(可跨商户查询)。
@Service
@RequiredArgsConstructor
public class AppAdminAllocAutoTaskService {

    private final AllocAutoTaskService allocAutoTaskService;

    /// 分页查询(运营端)
    public PageResult<AllocAutoTaskResult> pageForAdmin(PageParam pageParam, AllocAutoTaskQuery query) {
        return allocAutoTaskService.pageForAdmin(pageParam, query);
    }

    /// 重新执行自动分账任务
    public void retry(Long id, String mchNo) {
        allocAutoTaskService.retry(id, mchNo);
    }
}
