package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.payment.trade.alloc.convert.AllocOrderConvert;
import cn.daxpay.open.payment.trade.alloc.dao.AllocDetailManager;
import cn.daxpay.open.payment.trade.alloc.dao.AllocOrderManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocOrder;
import cn.daxpay.open.payment.trade.alloc.param.AllocFinishParam;
import cn.daxpay.open.payment.trade.alloc.param.AllocOrderQuery;
import cn.daxpay.open.payment.trade.alloc.param.AllocParam;
import cn.daxpay.open.payment.trade.alloc.result.AllocCreateResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocPreviewResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocDetailResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocFinishService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocStartService;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocSyncService;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 分账订单管理服务(商户端)
///
/// 商户端专属。强制当前商户隔离(租户过滤由 Manager 完成), 发起分账商户号由登录上下文决定。
@Service
@RequiredArgsConstructor
public class MchAllocService {

    private final AllocOrderManager allocOrderManager;
    private final AllocDetailManager allocDetailManager;
    private final AllocStartService allocStartService;
    private final AllocFinishService allocFinishService;
    private final AllocSyncService allocSyncService;
    private final TransService transService;
    private final PaymentContext paymentContext;

    /// 列表和导出均强制当前商户，租户拦截器额外兜底。
    public String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (mchNo == null || mchNo.isBlank()) {
            // 商户上下文缺失
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.merchant.dataErrorNoMchNo");
        }
        return mchNo;
    }

    /// 分账订单分页
    public PageResult<AllocOrderResult> page(PageParam pageParam, AllocOrderQuery query) {
        query.setMchNo(requireMchNo());
        Page<AllocOrder> page = allocOrderManager.page(pageParam, query);
        // 错误消息读时按请求语言重译(key/args 优先, 历史单回退 error_msg)
        PageResult<AllocOrderResult> pageResult = toPageResult(page, AllocOrderConvert.CONVERT::toResultWithErrorMsg);
        transService.translate(pageResult);
        return pageResult;
    }

    /// 分账订单详情(含明细)
    public AllocOrderResult findById(Long id) {
        AllocOrder entity = allocOrderManager.findById(id)
                .orElseThrow(() -> new DataNotExistException("pay.error.alloc.allocNotFound"));
        // 错误消息读时按请求语言重译(key/args 优先, 历史单回退 error_msg)
        AllocOrderResult result = AllocOrderConvert.CONVERT.toResultWithErrorMsg(entity);
        result.setDetails(AllocOrderConvert.CONVERT.toDetailResultsWithErrorMsg(
                allocDetailManager.findAllByAllocNo(entity.getAllocNo())));
        transService.translate(result);
        return result;
    }

    /// 分账明细列表
    public List<AllocDetailResult> details(String allocNo) {
        // 先校验主单归属(走租户过滤), 防止仅凭 allocNo 跨商户越权查询无租户列的明细表
        allocOrderManager.findByAllocNo(allocNo)
                .orElseThrow(() -> new DataNotExistException("pay.error.alloc.allocNotFound"));
        // 错误消息读时按请求语言重译(key/args 优先, 历史单回退 error_msg)
        return AllocOrderConvert.CONVERT.toDetailResultsWithErrorMsg(
                allocDetailManager.findAllByAllocNo(allocNo));
    }

    /// 只读预览，执行与发起相同的商户身份校验。
    public AllocPreviewResult preview(AllocParam param) {
        param.setMchNo(requireMchNo());
        return allocStartService.preview(param);
    }

    /// 发起分账(商户号由登录上下文决定, 忽略入参 mchNo)
    ///
    /// @return 平台分账单号
    public AllocCreateResult create(AllocParam param) {
        param.setMchNo(requireMchNo());
        String allocNo = allocStartService.start(param);
        return new AllocCreateResult()
                .setAllocNo(allocNo)
                .setBizAllocNo(param.getBizAllocNo());
    }

    /// 发起分账完结(多次分账收尾, 商户号由登录上下文决定, 忽略入参 mchNo)
    ///
    /// @return 平台完结单号
    public AllocCreateResult finish(AllocFinishParam param) {
        String allocNo = allocFinishService.finish(param);
        return new AllocCreateResult()
                .setAllocNo(allocNo)
                .setBizAllocNo(param.getBizAllocNo());
    }

    /// 同步分账状态
    public void sync(String allocNo) {
        allocSyncService.sync(allocNo);
    }

    /// 分页实体 → 分页结果
    private <T, R> PageResult<R> toPageResult(Page<T> page, java.util.function.Function<T, R> mapper) {
        var records = page.getRecords().stream().map(mapper).toList();
        return new PageResult<R>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(page.getSize())
                .setCurrent(page.getCurrent());
    }
}
