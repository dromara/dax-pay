package cn.daxpay.open.payment.app.merchant.service.trade;

import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoTaskQuery;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoTaskResult;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoTaskService;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/// # 商户移动端-自动分账任务服务
///
/// 薄壳转发至 [AllocAutoTaskService], 仅做端侧入口隔离, 不承载业务逻辑。
/// 商户号一律由控制器取自登录上下文后显式传入(参数不参与, 防越权)。
@Service
@RequiredArgsConstructor
public class AppMerchantAllocAutoTaskService {

    private final AllocAutoTaskService allocAutoTaskService;

    /// 分页查询(当前商户)
    public PageResult<AllocAutoTaskResult> pageForMerchant(PageParam pageParam, String mchNo,
                                                          AllocAutoTaskQuery query) {
        return allocAutoTaskService.pageForMerchant(pageParam, mchNo, query);
    }

    /// 重新执行自动分账任务
    public void retry(Long id, String mchNo) {
        allocAutoTaskService.retry(id, mchNo);
    }
}
