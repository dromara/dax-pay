package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.abnormal.convert.AbnormalOrderConvert;
import cn.daxpay.open.payment.trade.abnormal.dao.AbnormalOrderManager;
import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.abnormal.param.AbnormalOrderQuery;
import cn.daxpay.open.payment.trade.abnormal.result.AbnormalOrderResult;
import cn.daxpay.open.payment.trade.abnormal.service.AbnormalOrderService;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Objects;

/// # 异常订单(商户端)
///
/// 强制按 [PaymentContext#getMchNo] 过滤；行级隔离另由 TenantLine 兜底。
/// 处置动作(确认成功/忽略)已对商户开放(2026-12-05, 原 2026-08-29 商户端只读口径变更),
/// 按商户角色权限码 `trade:abnormal-order:manage` 控制, 且按 id + mchNo 显式校验归属。
@Service
@RequiredArgsConstructor
public class MchAbnormalOrderService {

    private final PaymentContext paymentContext;
    private final AbnormalOrderManager abnormalOrderManager;
    private final AbnormalOrderService abnormalOrderService;
    private final MchPayCallbackRecordService callbackRecordService;

    /// 分页查询(强制当前商户)
    public PageResult<AbnormalOrderResult> page(PageParam pageParam, AbnormalOrderQuery query) {
        query.setMchNo(requireMchNo());
        Page<AbnormalOrder> page = abnormalOrderManager.page(pageParam, query);
        boolean viewable = !page.getRecords().isEmpty() && callbackRecordService.hasNotifyPermission();
        var records = page.getRecords().stream().map(order -> toResult(order, viewable)).toList();
        return new PageResult<AbnormalOrderResult>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(page.getSize())
                .setCurrent(page.getCurrent());
    }

    /// 详情
    public AbnormalOrderResult findById(Long id) {
        AbnormalOrder abnormal = requireOwned(id, requireMchNo());
        return toResult(abnormal, callbackRecordService.hasNotifyPermission());
    }

    /// 历史快照可能没有回调记录 ID，直接按回调报文权限裁剪，独立于异常单处置权限
    private AbnormalOrderResult toResult(AbnormalOrder order, boolean viewable) {
        AbnormalOrderResult result = AbnormalOrderConvert.CONVERT.toResult(order);
        result.setCallbackNotifyViewable(viewable);
        if (!viewable) {
            result.setCallbackNotifyInfo(null);
        }
        return result;
    }

    /// 确认成功(商户自助核实通道已收款, 订单翻转为 SUCCESS 并补发通知)
    public void confirmSuccess(Long id, String remark) {
        String mchNo = requireMchNo();
        // 归属校验: 越权按不存在处理, 不暴露他商户数据
        this.requireOwned(id, mchNo);
        // 委托核心处置, 核心按 mchNo 二次校验归属
        abnormalOrderService.confirmSuccess(id, mchNo, currentHandler(), remark);
    }

    /// 忽略(商户核实无需入账)
    public void ignore(Long id, String remark) {
        String mchNo = requireMchNo();
        // 归属校验: 越权按不存在处理, 不暴露他商户数据
        this.requireOwned(id, mchNo);
        // 委托核心处置, 核心按 mchNo 二次校验归属
        abnormalOrderService.ignore(id, mchNo, currentHandler(), remark);
    }

    /// 加载并断言异常单归属当前商户
    private AbnormalOrder requireOwned(Long id, String mchNo) {
        return abnormalOrderManager.findByIdAndMchNo(id, mchNo)
                .orElseThrow(() -> new DataNotExistException("pay.error.abnormal.notFound"));
    }

    /// 当前操作人账号(留痕)
    private String currentHandler() {
        return SecurityUtil.getCurrentUser().map(UserDetail::getAccount).orElse("system");
    }

    /// 解析并强制写入当前商户号
    private String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 商户: 数据错误未发现商户号
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.merchant.dataErrorNoMchNo");
        }
        return mchNo;
    }
}
