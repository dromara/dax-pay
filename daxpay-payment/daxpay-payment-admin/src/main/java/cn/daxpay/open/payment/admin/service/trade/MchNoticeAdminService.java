package cn.daxpay.open.payment.admin.service.trade;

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
import cn.daxpay.open.payment.trade.record.service.TradeBizLocator;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 商户出站通知管理服务
///
@Slf4j
@Service
@RequiredArgsConstructor
public class MchNoticeAdminService {

    private final MchNoticeTaskManager taskManager;
    private final MchNoticeRecordManager recordManager;
    private final NoticeSendEngine noticeSendEngine;
    private final TransService transService;
    private final TradeBizLocator tradeBizLocator;

    /// 任务分页
    public PageResult<MchNoticeTaskResult> pageTask(PageParam pageParam, MchNoticeTaskQuery query) {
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
        transService.translate(pageResult);
        return pageResult;
    }

    /// 任务详情
    public MchNoticeTaskResult findTaskById(Long id) {
        MchNoticeTask task = taskManager.findById(id)
                .orElseThrow(() -> new DataNotExistException("error.payment.order.callbackTaskNotExist"));
        MchNoticeTaskResult result = MchNoticeTaskConvert.CONVERT.toResult(task);
        tradeBizLocator.fillNotices(List.of(result));
        // 错误信息落库为 i18n messageKey, 查询时按当前请求语言翻译
        result.setErrorMsg(NoticeErrorMsgUtil.translate(result.getErrorMsg()));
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
}
