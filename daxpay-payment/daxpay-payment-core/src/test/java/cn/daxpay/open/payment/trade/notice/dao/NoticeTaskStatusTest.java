package cn.daxpay.open.payment.trade.notice.dao;

import java.util.List;

import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import cn.daxpay.open.payment.trade.notice.param.MchNoticeTaskQuery;
import cn.daxpay.open.payment.trade.notice.result.MchNoticeTaskResult;
import cn.daxpay.open.payment.trade.record.param.PayCallbackRecordQuery;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoticeTaskStatusTest {

    @Test
    void exhaustedRetryWithOldScheduleIsFailed() {
        var time = OffsetDateTime.parse("2026-12-19T00:00:00+09:00");
        var task = new MchNoticeTaskResult().setSuccess(false).setSendCount(0);
        assertEquals("pending", task.getStatus());
        task.setSendCount(1).setLatestTime(time);
        assertEquals("fail", task.getStatus());
        task.setNextTime(time.plusMinutes(1));
        assertEquals("retry", task.getStatus());
        task.setLatestTime(time.plusMinutes(2));
        assertEquals("fail", task.getStatus());
        task.setSuccess(true);
        assertEquals("success", task.getStatus());
    }

    @Test
    void stoppedUnsentTaskIsFailedAndExcludedFromPendingScan() {
        var task = new MchNoticeTaskResult().setSendCount(0)
                .setErrorMsg(MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS);
        assertEquals("fail", task.getStatus());

        var pending = new QueryWrapper<MchNoticeTask>();
        MchNoticeTaskManager.appendStatus(pending, "pending");
        assertTrue(pending.getSqlSegment().contains("error_msg <>"));
        assertTrue(pending.getParamNameValuePairs().containsValue(MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS));

        var fail = new QueryWrapper<MchNoticeTask>();
        MchNoticeTaskManager.appendStatus(fail, "fail");
        assertTrue(fail.getSqlSegment().contains("OR error_msg ="));
        assertTrue(fail.getParamNameValuePairs().containsValue(MchNoticeTask.SUPERSEDED_BY_PAYMENT_SUCCESS));
    }

    @Test
    void staleScanIncludesPendingAndUnexecutedFinalRetry() {
        var cutoff = OffsetDateTime.parse("2026-12-19T00:00:00Z");
        var query = MchNoticeTaskManager.staleQuery(cutoff);
        String sql = query.getSqlSegment();
        assertTrue(sql.contains(") OR (success ="), sql);
        assertTrue(sql.contains("create_time <="));
        assertTrue(sql.contains("latest_time IS NULL"));
        assertTrue(sql.contains("send_count ="));
        assertTrue(sql.contains("next_time <="));
        assertTrue(sql.contains("next_time > latest_time"));
        assertFalse(sql.contains("delay_count"));
        assertEquals(2, query.getParamNameValuePairs().values().stream().filter(cutoff::equals).count());
    }

    @Test
    void statusDoesNotBecomeAColumnAndOriginalSuccessStillWorks() {
        var start = OffsetDateTime.parse("2026-12-19T00:00:00+09:00");
        var end = start.plusDays(1).minusNanos(1);
        var task = new MchNoticeTaskQuery().setSuccess(false).setStatus("retry")
                .setCreateTimeStart(start).setCreateTimeEnd(end);
        QueryWrapper<MchNoticeTask> query = QueryGenerator.generator(task);
        MchNoticeTaskManager.appendStatus(query, task.getStatus());
        String sql = query.getSqlSegment();
        assertFalse(sql.contains("status"));
        assertTrue(sql.contains("success"));
        assertTrue(sql.contains("next_time > latest_time"));
        var callback = new PayCallbackRecordQuery().setCreateTimeStart(start).setCreateTimeEnd(end);
        for (var wrapper : List.of(query, QueryGenerator.generator(callback))) {
            assertTrue(wrapper.getSqlSegment().contains("create_time >="));
            assertTrue(wrapper.getSqlSegment().contains("create_time <="));
            assertTrue(wrapper.getParamNameValuePairs().containsValue(start));
            assertTrue(wrapper.getParamNameValuePairs().containsValue(end));
        }
    }
}
