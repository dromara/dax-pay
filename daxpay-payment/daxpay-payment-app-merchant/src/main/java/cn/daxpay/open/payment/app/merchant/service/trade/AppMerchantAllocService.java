package cn.daxpay.open.payment.app.merchant.service.trade;

import cn.daxpay.open.payment.merchant.service.trade.MchAllocService;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveService;
import cn.daxpay.open.payment.trade.alloc.param.AllocFinishParam;
import cn.daxpay.open.payment.trade.alloc.param.AllocOrderQuery;
import cn.daxpay.open.payment.trade.alloc.param.AllocParam;
import cn.daxpay.open.payment.trade.alloc.param.AllocReceiverLedgerQuery;
import cn.daxpay.open.payment.trade.alloc.result.AllocReceiverLedgerResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocPreviewResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocCreateResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocDetailResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 商户移动端-分账订单服务
///
/// 转发至 [MchAllocService]。查询、发起分账、分账完结与同步, 商户号由登录上下文决定。
@Service
@RequiredArgsConstructor
public class AppMerchantAllocService {

    private final MchAllocService mchAllocService;
    private final AllocReceiverArchiveService receiverArchiveService;

    /// 跨产品查询只允许本商户，覆盖客户端提供的商户号。
    public PageResult<AllocReceiverLedgerResult> receiverPage(PageParam pageParam, AllocReceiverLedgerQuery query) {
        query.setMchNo(mchAllocService.requireMchNo());
        return receiverArchiveService.page(pageParam, query);
    }

    /// 预览与提交共用商户端归属校验。
    public AllocPreviewResult preview(AllocParam param) {
        return mchAllocService.preview(param);
    }

    /// 分页查询
    public PageResult<AllocOrderResult> page(PageParam pageParam, AllocOrderQuery query) {
        return mchAllocService.page(pageParam, query);
    }

    /// 详情查询
    public AllocOrderResult findById(Long id) {
        return mchAllocService.findById(id);
    }

    /// 分账明细分页
    public List<AllocDetailResult> details(String allocNo) {
        return mchAllocService.details(allocNo);
    }

    /// 发起分账(商户号由登录上下文决定)
    public AllocCreateResult create(AllocParam param) {
        return mchAllocService.create(param);
    }

    /// 发起分账完结(多次分账收尾, 商户号由登录上下文决定)
    public AllocCreateResult finish(AllocFinishParam param) {
        return mchAllocService.finish(param);
    }

    /// 同步分账状态
    public void sync(String allocNo) {
        mchAllocService.sync(allocNo);
    }
}
