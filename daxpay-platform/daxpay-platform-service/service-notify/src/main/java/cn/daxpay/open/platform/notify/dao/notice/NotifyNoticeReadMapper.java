package cn.daxpay.open.platform.notify.dao.notice;

import cn.daxpay.open.platform.notify.entity.notice.NotifyNoticeRead;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeReadDetailResult;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeReadStatResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.OffsetDateTime;
import java.util.List;

/// 公告已读记录
@Mapper
public interface NotifyNoticeReadMapper extends MPJBaseMapper<NotifyNoticeRead> {

    /// 受众集合 CTE(应读口径)
    ///
    /// 与公告可见性判定同源: 端级受众按 audience 匹配;
    /// 排除超管与停用用户, 与收件人解析器(listEnabledNonAdminIdsByClientCode)的口径一致.
    ///
    /// 注意: 可空参数一律显式 `jdbcType=VARCHAR`: PG 无法从 `? IS NULL` 推断参数类型,
    /// 会报 `could not determine data type of parameter $N`(实测 audience 为空时必现).
    String AUDIENCE_CTE = """
        WITH audience_users AS (
            SELECT u.id, u.name, u.account, u.client_code
            FROM iam_user_info u
            WHERE u.deleted = false
              AND u.status = 'normal'
              AND u.administrator = false
              AND (#{audience,jdbcType=VARCHAR} = 'ALL' OR u.client_code = lower(#{audience,jdbcType=VARCHAR}))
        )
        """;

    /// 已读回执统计(应读/已读/忽略三个数一次取回)
    @Select(AUDIENCE_CTE + """
        SELECT
            (SELECT COUNT(*) FROM audience_users) AS expect_count,
            (SELECT COUNT(*) FROM notify_notice_read r
              JOIN audience_users a ON a.id = r.user_id
             WHERE r.notice_id = #{noticeId} AND r.is_ignored = false) AS read_count,
            (SELECT COUNT(*) FROM notify_notice_read r
              JOIN audience_users a ON a.id = r.user_id
             WHERE r.notice_id = #{noticeId} AND r.is_ignored = true) AS ignored_count
        """)
    NotifyNoticeReadStatResult statRead(@Param("noticeId") Long noticeId,
                                        @Param("audience") String audience);

    /// 已读回执明细分页(以受众集合为左表, 回执只是可选右表)
    ///
    /// readState 为空表示不筛选, 其比较同样需要显式 jdbcType(PG 无法推断 `? IS NULL` 的类型).
    /// @param readState 筛选: read已读/unread未读/ignored忽略, 为空返回全部
    @Select(AUDIENCE_CTE + """
        SELECT a.id AS user_id, a.name AS user_name, a.account, a.client_code,
               r.read_time, COALESCE(r.is_ignored, false) AS is_ignored
        FROM audience_users a
        LEFT JOIN notify_notice_read r ON r.notice_id = #{noticeId} AND r.user_id = a.id
        WHERE (#{readState,jdbcType=VARCHAR} IS NULL
               OR (#{readState,jdbcType=VARCHAR} = 'read' AND r.user_id IS NOT NULL AND r.is_ignored = false)
               OR (#{readState,jdbcType=VARCHAR} = 'unread' AND r.user_id IS NULL)
               OR (#{readState,jdbcType=VARCHAR} = 'ignored' AND r.is_ignored = true))
        ORDER BY a.id
        """)
    Page<NotifyNoticeReadDetailResult> pageReadDetail(Page<NotifyNoticeReadDetailResult> page,
                                                      @Param("noticeId") Long noticeId,
                                                      @Param("audience") String audience,
                                                      @Param("readState") String readState);

    /// 插入或更新阅读记录(单条已读/忽略用)
    ///
    /// 依赖表既有唯一约束 uk_notify_notice_read (user_id, notice_id): 无记录则插入, 已有则刷新阅读时间与忽略标记;
    /// 取代"先查后插"的写法, 同用户多端并发标记已读天然幂等(旧写法并发方会撞唯一约束报错).
    /// 主键由调用方生成(雪花 id), 手写 SQL 不经过 MyBatis-Plus 的主键填充.
    @Insert("""
        INSERT INTO notify_notice_read (id, user_id, notice_id, read_time, is_ignored, create_time)
        VALUES (#{id}, #{userId}, #{noticeId}, #{readTime}, #{isIgnored}, #{readTime})
        ON CONFLICT (user_id, notice_id)
        DO UPDATE SET read_time = EXCLUDED.read_time, is_ignored = EXCLUDED.is_ignored
        """)
    void upsertRead(@Param("id") Long id, @Param("userId") Long userId, @Param("noticeId") Long noticeId,
                    @Param("readTime") OffsetDateTime readTime, @Param("isIgnored") boolean isIgnored);

    /// 批量插入阅读记录, 已存在的静默跳过(全部已读用)
    ///
    /// 一次性补齐所有可见未读公告的阅读记录, 依赖唯一约束 DO NOTHING 保证幂等,
    /// 已有记录(含已忽略)不覆盖其原始阅读时间.
    @Insert("""
        <script>
        INSERT INTO notify_notice_read (id, user_id, notice_id, read_time, is_ignored, create_time)
        VALUES
        <foreach collection="records" item="r" separator=",">
            (#{r.id}, #{r.userId}, #{r.noticeId}, #{r.readTime}, #{r.isIgnored}, #{r.readTime})
        </foreach>
        ON CONFLICT (user_id, notice_id) DO NOTHING
        </script>
        """)
    void insertIgnoreConflict(@Param("records") List<NotifyNoticeRead> records);
}
