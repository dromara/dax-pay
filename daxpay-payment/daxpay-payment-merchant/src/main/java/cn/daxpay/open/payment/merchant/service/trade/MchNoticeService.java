package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.notice.convert.MchNoticeRecordConvert;
import cn.daxpay.open.payment.trade.notice.convert.MchNoticeTaskConvert;
import cn.daxpay.open.payment.trade.notice.dao.MchNoticeRecordManager;
import cn.daxpay.open.payment.trade.notice.dao.MchNoticeTaskManager;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeRecord;
import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import cn.daxpay.open.payment.trade.notice.param.MchNoticeRecordQuery;
import cn.daxpay.open.payment.trade.notice.param.MchNoticeTaskQuery;
import cn.daxpay.open.payment.trade.notice.result.MchNoticeRecordResult;
import cn.daxpay.open.payment.trade.notice.result.MchNoticeTaskResult;
import cn.daxpay.open.payment.trade.notice.service.NoticeSendEngine;
import cn.daxpay.open.payment.trade.notice.util.NoticeErrorMsgUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.payment.trade.record.service.TradeBizLocator;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/// # 商户出站通知(商户端)
///
/// 强制按 [PaymentContext#getMchNo] 过滤；行级隔离另由 TenantLine 兜底。
@Slf4j
@Service
@RequiredArgsConstructor
public class MchNoticeService {

    private final PaymentContext paymentContext;
    private final MchNoticeTaskManager taskManager;
    private final MchNoticeRecordManager recordManager;
    private final NoticeSendEngine noticeSendEngine;
    private final TransService transService;
    private final TradeBizLocator tradeBizLocator;

    /// 任务分页
    public PageResult<MchNoticeTaskResult> pageTask(PageParam pageParam, MchNoticeTaskQuery query) {
        forceMchNo(query);
        Page<MchNoticeTask> page = taskManager.page(pageParam, query);
        var records = page.getRecords().stream().map(MchNoticeTaskConvert.CONVERT::toResult).toList();
        tradeBizLocator.fillNotices(records);
        // 错误信息落库为 i18n messageKey, 查询时按当前请求语言翻译
        records.forEach(record -> record.setErrorMsg(NoticeErrorMsgUtil.translate(record.getErrorMsg())));
        PageResult<MchNoticeTaskResult> pageResult = new PageResult<MchNoticeTaskResult>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(page.getSize())
                .setCurrent(page.getCurrent());
        // 翻译事件码与商户名称
        transService.translate(pageResult);
        return pageResult;
    }

    /// 任务详情
    public MchNoticeTaskResult findTaskById(Long id) {
        MchNoticeTask task = taskManager.findById(id)
                .filter(row -> requireMchNo().equals(row.getMchNo()))
                .orElseThrow(() -> new DataNotExistException("error.payment.order.callbackTaskNotExist"));
        MchNoticeTaskResult result = MchNoticeTaskConvert.CONVERT.toResult(task);
        tradeBizLocator.fillNotices(List.of(result));
        // 错误信息落库为 i18n messageKey, 查询时按当前请求语言翻译
        result.setErrorMsg(NoticeErrorMsgUtil.translate(result.getErrorMsg()));
        // 翻译事件码与商户名称
        transService.translate(result);
        return result;
    }

    /// 手动重发
    public void resend(Long id) {
        taskManager.findById(id)
                .orElseThrow(() -> new DataNotExistException("error.payment.order.callbackTaskNotExist"));
        noticeSendEngine.sendManual(id);
    }

    /// 发送记录分页
    public PageResult<MchNoticeRecordResult> pageRecord(PageParam pageParam, MchNoticeRecordQuery query) {
        forceMchNo(query);
        Page<MchNoticeRecord> page = recordManager.page(pageParam, query);
        var records = page.getRecords().stream().map(MchNoticeRecordConvert.CONVERT::toResult).toList();
        // 错误信息落库为 i18n messageKey, 查询时按当前请求语言翻译
        records.forEach(record -> record.setErrorMsg(NoticeErrorMsgUtil.translate(record.getErrorMsg())));
        return new PageResult<MchNoticeRecordResult>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(page.getSize())
                .setCurrent(page.getCurrent());
    }

    private void forceMchNo(MchNoticeTaskQuery query) {
        query.setMchNo(requireMchNo());
    }

    private void forceMchNo(MchNoticeRecordQuery query) {
        query.setMchNo(requireMchNo());
    }

    private String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 商户: 数据错误未发现商户号
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.merchant.dataErrorNoMchNo");
        }
        return mchNo;
    }
}
