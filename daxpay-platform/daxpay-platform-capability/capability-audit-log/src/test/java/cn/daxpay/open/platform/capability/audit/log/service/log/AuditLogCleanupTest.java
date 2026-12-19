package cn.daxpay.open.platform.capability.audit.log.service.log;

import cn.daxpay.open.platform.capability.audit.log.dao.LoginLogDbMapper;
import cn.daxpay.open.platform.capability.audit.log.dao.OperateLogDbMapper;
import cn.daxpay.open.platform.capability.audit.log.dao.UnipayApiLogDbMapper;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import org.apache.ibatis.annotations.Delete;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuditLogCleanupTest {

    @Test
    void rejectsUnsafeRetentionBeforeAnyDelete() {
        for (int days : new int[]{-1, 0, 59}) {
            var error = assertThrows(BizInfoException.class,
                    () -> AuditLogCleanup.deleteByDay(days, (cutoff, size) -> fail("不能执行删除")));
            assertEquals("log.minRetentionDays", error.resolveMessageKey());
            assertArrayEquals(new Object[]{60}, error.getArgs());
        }
    }

    @Test
    void fixesCutoffAcrossFullAndPartialBatches() {
        var cutoffs = new ArrayList<OffsetDateTime>();
        var before = OffsetDateTime.now(ZoneOffset.UTC).minusDays(60);
        AuditLogCleanup.deleteByDay(60, (cutoff, size) -> {
            assertEquals(5000, size.intValue());
            cutoffs.add(cutoff);
            return cutoffs.size() < 3 ? size : 1;
        });
        assertEquals(3, cutoffs.size());
        var first = cutoffs.getFirst();
        assertEquals(ZoneOffset.UTC, first.getOffset());
        assertFalse(first.isBefore(before));
        assertFalse(first.isAfter(OffsetDateTime.now(ZoneOffset.UTC).minusDays(60)));
        assertTrue(cutoffs.stream().allMatch(first::equals));
    }

    @Test
    void allThreeLogTablesLimitPhysicalDeletes() throws Exception {
        for (var mapper : List.of(LoginLogDbMapper.class, OperateLogDbMapper.class, UnipayApiLogDbMapper.class)) {
            boolean login = mapper.equals(LoginLogDbMapper.class);
            var method = mapper.getMethod(login ? "deleteByLoginTimeBefore" : "deleteByOperateTimeBefore",
                    OffsetDateTime.class, int.class);
            var sql = method.getAnnotation(Delete.class).value()[0];
            assertTrue(sql.contains("WHERE id IN"));
            assertTrue(sql.contains((login ? "login_time" : "operate_time") + " <= #{offset} LIMIT #{batchSize}"));
        }
    }
}
