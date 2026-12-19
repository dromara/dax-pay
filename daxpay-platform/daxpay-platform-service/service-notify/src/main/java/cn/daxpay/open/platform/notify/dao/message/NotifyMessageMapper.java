package cn.daxpay.open.platform.notify.dao.message;

import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.param.message.NotifyManualMessageQuery;
import cn.daxpay.open.platform.notify.result.message.NotifyManualMessageResult;
import cn.daxpay.open.platform.notify.result.message.NotifyMessageRecipientResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Insert;
import cn.daxpay.open.platform.notify.param.notice.NotifyUserNoticeQuery;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeBriefResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/// 个人消息
@Mapper
public interface NotifyMessageMapper extends DaxJoinMapper<NotifyMessage> {

    /// 仅返回当前用户未撤回的消息，先过滤未读等条件，再按 ID 倒序分页
    @Select("""
        <script>
        SELECT m.id, 'message' AS type, m.title, left(m.content, 120) AS message, m.level,
               m.link, m.create_time, m.biz_type, m.biz_no, m.biz_id, m.client_code, m.biz_count, m.is_read
        FROM notify_message m
        WHERE m.deleted = false AND m.revoked = false AND m.user_id = #{userId}
          <if test="query.onlyUnread == true">AND m.is_read = false</if>
          <if test="query.title != null and query.title != ''">AND m.title ILIKE CONCAT('%', #{query.title}, '%')</if>
          <if test="query.level != null and query.level != ''">AND m.level = #{query.level}</if>
          <if test="query.bizTypePrefix != null and query.bizTypePrefix != ''">
              AND m.biz_type LIKE CONCAT(#{query.bizTypePrefix}, '%')
          </if>
        ORDER BY m.id DESC
        </script>
        """)
    Page<NotifyNoticeBriefResult> pageForUser(Page<NotifyNoticeBriefResult> page,
                                              @Param("userId") Long userId,
                                              @Param("query") NotifyUserNoticeQuery query);

    /// 批量插入个人消息, 幂等键冲突的静默跳过(普通事件)
    ///
    /// 依赖部分唯一索引 uk_notify_message_dedup(dedup_key) WHERE deleted=false AND dedup_key IS NOT NULL:
    /// 同一事件对同一收件人重复投递(通道回调重放/逐单同步重跑/定时任务重跑)只落一行.
    /// 主键由调用方生成(雪花 id), 手写 SQL 不经过 MyBatis-Plus 的主键填充.
    @Insert("""
        <script>
        INSERT INTO notify_message (id, user_id, title, content, source, link, is_read,
                                    biz_type, biz_no, biz_id, level, dedup_key, client_code, biz_count,
                                    sender_id, sender_client,
                                    create_time, deleted, version)
        VALUES
        <foreach collection="list" item="m" separator=",">
            (#{m.id}, #{m.userId}, #{m.title}, #{m.content}, #{m.source}, #{m.link}, false,
             #{m.bizType}, #{m.bizNo}, #{m.bizId}, #{m.level}, #{m.dedupKey}, #{m.clientCode}, 1,
             #{m.senderId}, #{m.senderClient},
             #{m.createTime}, false, 0)
        </foreach>
        ON CONFLICT (dedup_key) WHERE deleted = false AND dedup_key IS NOT NULL DO NOTHING
        </script>
        """)
    int insertIgnoreConflict(@Param("list") List<NotifyMessage> list);

    /// 批量插入个人消息, 幂等键冲突时累加聚合计数(高频聚合事件)
    ///
    /// 高频聚合事件的每笔业务单号都不同, 按单号去重等于没去重,
    /// 因此幂等键按"主体 + 时间窗"构造; 窗口内重复命中只累加 biz_count, 不重复打扰用户.
    @Insert("""
        <script>
        INSERT INTO notify_message (id, user_id, title, content, source, link, is_read,
                                    biz_type, biz_no, biz_id, level, dedup_key, client_code, biz_count,
                                    sender_id, sender_client,
                                    create_time, deleted, version)
        VALUES
        <foreach collection="list" item="m" separator=",">
            (#{m.id}, #{m.userId}, #{m.title}, #{m.content}, #{m.source}, #{m.link}, false,
             #{m.bizType}, #{m.bizNo}, #{m.bizId}, #{m.level}, #{m.dedupKey}, #{m.clientCode}, 1,
             #{m.senderId}, #{m.senderClient},
             #{m.createTime}, false, 0)
        </foreach>
        ON CONFLICT (dedup_key) WHERE deleted = false AND dedup_key IS NOT NULL
        DO UPDATE SET biz_count = notify_message.biz_count + 1,
                      last_modified_time = EXCLUDED.create_time
        </script>
        """)
    int upsertAggregateCount(@Param("list") List<NotifyMessage> list);

    /// 台账按批次聚合分页(手工 + 系统事件)
    ///
    /// 一次发送对 N 个收件人写 N 行, 列表必须按 biz_no(批次号) 收敛成一行, 否则运营看到的是收件人明细而非发送记录.
    /// bizType 分流: manual=仅手工发送(维持发送端隔离, 只看本端运营发出的);
    /// system=仅系统事件(biz_type&lt;&gt;'manual', 事件投递无发送端概念不做 sender_client 过滤);
    /// 空=两类都查(手工仍限本端, 系统全量). keyword/senderId/revoked 筛选对两类一致生效.
    /// 发送人姓名经 iam_user_info 关联, 系统消息(sender_id 为空)或用户已删时为空, 由前端回退展示.
    /// 撤回为批次级标记, 聚合用 BOOL_OR 呈现(整批同值, 防御未来部分撤回口径).
    /// bizType 用于 `? = 'manual'` 与 `? IS NULL` 双形态判断, 显式 jdbcType 避免 PG 无法推断 `? IS NULL` 类型.
    @Select("""
        <script>
        SELECT m.biz_no AS biz_no, m.title, m.content, m.link, m.level,
               m.biz_type AS biz_type,
               m.sender_id AS sender_id, m.sender_client AS sender_client,
               u.name AS sender_name,
               COUNT(*) AS recipient_count,
               SUM(CASE WHEN m.is_read = true THEN 1 ELSE 0 END) AS read_count,
               BOOL_OR(m.revoked) AS revoked,
               MIN(m.create_time) AS create_time
        FROM notify_message m
        LEFT JOIN iam_user_info u ON u.id = m.sender_id AND u.deleted = false
        WHERE m.deleted = false
          AND (
               (#{query.bizType,jdbcType=VARCHAR} = 'manual'
                 AND m.biz_type = 'manual'
                 AND m.sender_client = #{query.senderClient})
            OR (#{query.bizType,jdbcType=VARCHAR} = 'system'
                 AND m.biz_type &lt;&gt; 'manual')
            OR (#{query.bizType,jdbcType=VARCHAR} IS NULL
                 AND (m.biz_type &lt;&gt; 'manual'
                      OR m.sender_client = #{query.senderClient}))
          )
          <if test="query.senderId != null">
              AND m.sender_id = #{query.senderId}
          </if>
          <if test="query.revoked != null">
              AND m.revoked = #{query.revoked}
          </if>
          <if test="query.keyword != null and query.keyword != ''">
              AND m.title LIKE CONCAT('%', #{query.keyword}, '%')
          </if>
        GROUP BY m.biz_no, m.title, m.content, m.link, m.level, m.biz_type, m.sender_id, m.sender_client, u.name
        ORDER BY MIN(m.create_time) DESC
        </script>
        """)
    Page<NotifyManualMessageResult> pageManualGroup(Page<NotifyManualMessageResult> page,
                                                     @Param("query") NotifyManualMessageQuery query);

    /// 收件人明细分页(按批次号下钻批次内全部收件人行)
    ///
    /// 已撤回批次照常可查: 撤回只影响收件人侧可见性, 台账与明细的分母口径保持稳定.
    /// readState 语义与公告回执一致: read=已读 / unread=未读 / 空=全部;
    /// readState 参与 `? IS NULL` 判断, 显式 jdbcType(PG 无法推断 `? IS NULL` 的类型, 公告回执踩过).
    @Select("""
        SELECT m.user_id AS user_id, u.name AS user_name, u.account AS username,
               m.client_code AS client_code,
               m.is_read AS is_read, m.read_time AS read_time
        FROM notify_message m
        LEFT JOIN iam_user_info u ON u.id = m.user_id AND u.deleted = false
        WHERE m.deleted = false
          AND m.biz_no = #{bizNo,jdbcType=VARCHAR}
          AND (#{readState,jdbcType=VARCHAR} IS NULL
               OR (#{readState,jdbcType=VARCHAR} = 'read' AND m.is_read = true)
               OR (#{readState,jdbcType=VARCHAR} = 'unread' AND m.is_read = false))
        ORDER BY m.id DESC
        """)
    Page<NotifyMessageRecipientResult> pageRecipientDetail(Page<NotifyMessageRecipientResult> page,
                                                            @Param("bizNo") String bizNo,
                                                            @Param("readState") String readState);
}
