package cn.daxpay.open.platform.notify.dao;

import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.notify.dao.message.NotifyMessageManager;
import cn.daxpay.open.platform.notify.dao.message.NotifyMessageMapper;
import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import cn.daxpay.open.platform.notify.dao.notice.NotifyNoticeMapper;
import cn.daxpay.open.platform.notify.param.notice.NotifyUserNoticeQuery;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeBriefResult;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// 使用实际 Mapper 和分页插件运行查询，测试数据只存在于本次内存连接。
class NotifyUserPagingTest {

    private SqlSession session;

    @BeforeEach
    void open() {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;NON_KEYWORDS=LEVEL,TYPE,MESSAGE", "sa", "");
        var config = new MybatisConfiguration();
        config.setEnvironment(new Environment("test", new JdbcTransactionFactory(), dataSource));
        config.setMapUnderscoreToCamelCase(true);
        var interceptors = new MybatisPlusInterceptor();
        interceptors.addInnerInterceptor(new PaginationInnerInterceptor(DbType.POSTGRE_SQL));
        config.addInterceptor(interceptors);
        config.addMapper(NotifyMessageMapper.class);
        config.addMapper(NotifyNoticeMapper.class);
        session = new MybatisSqlSessionFactoryBuilder().build(config).openSession();
    }

    @AfterEach
    void close() {
        if (session != null) {
            session.close();
        }
    }

    @Test
    void oldestUnreadIsVisibleEvenAfterOneHundredNewerMessages() throws SQLException {
        try (var statement = session.getConnection().createStatement()) {
            statement.execute("""
                    CREATE TABLE notify_message (
                        id bigint primary key, user_id bigint, title varchar, content varchar, level varchar,
                        link varchar, create_time timestamp with time zone, biz_type varchar, biz_no varchar,
                        biz_id bigint, client_code varchar, biz_count int, is_read boolean, deleted boolean, revoked boolean)
                    """);
            statement.execute("""
                    INSERT INTO notify_message (id,user_id,title,level,biz_type,is_read,deleted,revoked)
                    SELECT x, 7, 'Trade', 'important', 'trade.refund', x > 1, false, false FROM system_range(1,101)
                    """);
            statement.execute("""
                    INSERT INTO notify_message (id,user_id,title,level,biz_type,is_read,deleted,revoked) VALUES
                        (102, 8, 'Trade', 'important', 'trade.refund', false, false, false),
                        (103, 7, 'Trade', 'important', 'trade.refund', false, false, true),
                        (104, 7, 'Trade', 'important', 'trade.refund', false, true, false)
                    """);
        }
        var mapper = session.getMapper(NotifyMessageMapper.class);
        var query = new NotifyUserNoticeQuery();
        var last = mapper.pageForUser(new Page<>(11, 10), 7L, query);
        assertEquals(101, last.getTotal());
        assertEquals(1L, last.getRecords().getFirst().getId());
        query.setOnlyUnread(true).setTitle("rade").setLevel("important").setBizTypePrefix("trade.");
        var unread = mapper.pageForUser(new Page<>(1, 10), 7L, query);
        assertEquals(1, unread.getTotal());
        assertEquals(1L, unread.getRecords().getFirst().getId());
        assertFalse(unread.getRecords().getFirst().getIsRead());
        assertEquals("message", unread.getRecords().getFirst().getType());
        assertEquals(0, mapper.pageForUser(new Page<>(), 7L, query.setTitle("unknown")).getTotal());
        assertEquals(0, mapper.pageForUser(new Page<>(), 7L, query.setTitle(null).setLevel("normal")).getTotal());
        assertEquals(0, mapper.pageForUser(new Page<>(), 7L, query.setLevel(null).setBizTypePrefix("mch.")).getTotal());
    }

    @Test
    void eventPagingRetainsEachRecipientAndExcludesManualOtherEventsAndDeletedRows() throws SQLException {
        // H2 独立连接，逻辑删除字段取 MyBatis-Plus 默认值 0/1。
        try (var statement = session.getConnection().createStatement()) {
            statement.execute("""
                    CREATE TABLE notify_message (
                        id bigint primary key, user_id bigint, client_code varchar, biz_type varchar, biz_no varchar,
                        is_read boolean, read_time timestamp with time zone, create_time timestamp with time zone,
                        sender_id bigint, sender_client varchar, deleted int, revoked boolean, biz_count int)
                    """);
            statement.execute("""
                    INSERT INTO notify_message (id,user_id,biz_type,biz_no,is_read,deleted,revoked,biz_count)
                    SELECT x, 7, 'mch.enabled', 'M', x > 1, 0, false, 1 FROM system_range(1,101)
                    """);
            statement.execute("""
                    INSERT INTO notify_message (id,user_id,biz_type,biz_no,is_read,deleted,sender_id,sender_client) VALUES
                        (102, 8, 'mch.enabled', NULL, NULL, 0, NULL, NULL),
                        (103, 7, 'mch.disabled', 'M', false, 0, NULL, NULL),
                        (104, 7, 'mch.enabled', 'M', false, 1, NULL, NULL),
                        (105, 7, 'manual', 'M', false, 0, 1, 'admin'),
                        (106, 7, 'mch.enabled', 'M', false, 0, 1, NULL),
                        (107, 7, 'mch.enabled', 'M', false, 0, NULL, 'admin')
                    """);
        }
        var manager = new NotifyMessageManager() {
            @Override
            public NotifyMessageMapper getBaseMapper() {
                return session.getMapper(NotifyMessageMapper.class);
            }

            @Override
            public Class<NotifyMessage> getEntityClass() {
                return NotifyMessage.class;
            }
        };
        var event = NotifyEventEnum.mchEnabled;
        var all = manager.pageEventDelivery(new PageParam(), event, null, null, null);
        assertEquals(102, all.getTotal());
        var filtered = manager.pageEventDelivery(new PageParam(11, 10), event, "M", 7L, null);
        assertEquals(101, filtered.getTotal());
        assertEquals(1L, filtered.getRecords().getFirst().getId());
        assertEquals(1, manager.pageEventDelivery(new PageParam(), event, "M", 7L, "unread").getTotal());
        assertEquals(100, manager.pageEventDelivery(new PageParam(), event, null, null, "read").getTotal());
        assertEquals(1, manager.pageEventDelivery(new PageParam(), event, null, 8L, "unknown").getTotal());
        assertEquals(0, manager.pageEventDelivery(new PageParam(), event, "M", 8L, null).getTotal());
    }

    @Test
    void audienceTimeWindowAndReadReceiptsMatchUnreadCount() throws SQLException {
        try (var statement = session.getConnection().createStatement()) {
            statement.execute("""
                    CREATE TABLE notify_notice (
                        id bigint primary key, title varchar, content varchar, severity varchar, is_top boolean,
                        create_time timestamp with time zone, audience varchar, deleted boolean, status varchar,
                        effective_time timestamp with time zone, expire_time timestamp with time zone)
                    """);
            statement.execute("CREATE TABLE notify_notice_read (notice_id bigint, user_id bigint, primary key(notice_id,user_id))");
            statement.execute("""
                    INSERT INTO notify_notice (id,title,severity,is_top,audience,deleted,status,effective_time,expire_time) VALUES
                        (1,'All','normal',true,'ALL',false,'published',null,null),
                        (2,'Merchant','important',false,'MERCHANT',false,'published',null,null),
                        (3,'Admin','important',false,'ADMIN',false,'published',null,null),
                        (4,'Draft','important',false,'ALL',false,'draft',null,null),
                        (5,'Expired','important',false,'ALL',false,'published',null,'2026-01-01 00:00:00+00'),
                        (6,'Future','important',false,'ALL',false,'published','2027-01-01 00:00:00+00',null),
                        (7,'Deleted','important',false,'ALL',true,'published',null,null)
                    """);
            statement.execute("INSERT INTO notify_notice_read VALUES (1,7), (2,8)");
        }
        var mapper = session.getMapper(NotifyNoticeMapper.class);
        var now = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        var query = new NotifyUserNoticeQuery();
        var all = mapper.pageForUser(new Page<>(), 7L, "MERCHANT", now, query);
        assertEquals(2, all.getTotal());
        assertEquals(List.of(1L, 2L), all.getRecords().stream().map(NotifyNoticeBriefResult::getId).toList());
        assertTrue(all.getRecords().getFirst().getIsRead());
        assertEquals("notice", all.getRecords().getFirst().getType());
        query.setOnlyUnread(true);
        var unread = mapper.pageForUser(new Page<>(), 7L, "MERCHANT", now, query);
        assertEquals(mapper.countVisibleUnread(7L, "MERCHANT", now), unread.getTotal());
        assertEquals(1, unread.getTotal());
        assertEquals(2L, unread.getRecords().getFirst().getId());
        assertEquals(0, mapper.pageForUser(new Page<>(), 7L, "MERCHANT", now, query.setLevel("normal")).getTotal());
        assertEquals(0, mapper.pageForUser(new Page<>(), 7L, "MERCHANT", now, query.setLevel(null).setTitle("All")).getTotal());
    }
}
