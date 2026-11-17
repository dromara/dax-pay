package cn.daxpay.open.platform.notify.dao.message;

import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.param.message.NotifyManualMessageQuery;
import cn.daxpay.open.platform.notify.result.message.NotifyManualMessageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.base.MPJBaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/// 个人消息
@Mapper
public interface NotifyMessageMapper extends MPJBaseMapper<NotifyMessage> {

    /// 批量插入个人消息, 幂等键冲突的静默跳过(普通事件)
    ///
    /// 依赖部分唯一索引 uk_notify_message_dedup(dedup_key) WHERE deleted=false AND dedup_key IS NOT NULL:
    /// 同一事件对同一收件人重复投递(通道回调重放/逐单同步重跑/定时任务重跑)只落一行.
    /// 主键由调用方生成(雪花 id), 手写 SQL 不经过 MyBatis-Plus 的主键填充.
    @Insert("""
        <script>
        INSERT INTO notify_message (id, user_id, title, content, source, link, extra, is_read,
                                    biz_type, biz_no, biz_id, level, dedup_key, mch_no, client_code, biz_count,
                                    sender_id, sender_client,
                                    create_time, deleted, version)
        VALUES
        <foreach collection="list" item="m" separator=",">
            (#{m.id}, #{m.userId}, #{m.title}, #{m.content}, #{m.source}, #{m.link}, #{m.extra}, false,
             #{m.bizType}, #{m.bizNo}, #{m.bizId}, #{m.level}, #{m.dedupKey}, #{m.mchNo}, #{m.clientCode}, 1,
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
        INSERT INTO notify_message (id, user_id, title, content, source, link, extra, is_read,
                                    biz_type, biz_no, biz_id, level, dedup_key, mch_no, client_code, biz_count,
                                    sender_id, sender_client,
                                    create_time, deleted, version)
        VALUES
        <foreach collection="list" item="m" separator=",">
            (#{m.id}, #{m.userId}, #{m.title}, #{m.content}, #{m.source}, #{m.link}, #{m.extra}, false,
             #{m.bizType}, #{m.bizNo}, #{m.bizId}, #{m.level}, #{m.dedupKey}, #{m.mchNo}, #{m.clientCode}, 1,
             #{m.senderId}, #{m.senderClient},
             #{m.createTime}, false, 0)
        </foreach>
        ON CONFLICT (dedup_key) WHERE deleted = false AND dedup_key IS NOT NULL
        DO UPDATE SET biz_count = notify_message.biz_count + 1,
                      last_modified_time = EXCLUDED.create_time
        </script>
        """)
    int upsertAggregateCount(@Param("list") List<NotifyMessage> list);

    /// 手工消息按批次聚合分页
    ///
    /// 一次发送对 N 个收件人写 N 行, 列表必须按 biz_no(批次号) 收敛成一行, 否则运营看到的是收件人明细而非发送记录.
    /// 只查 biz_type='manual': 事件驱动的系统消息由各自业务页承担, 不进运营的已发消息台账.
    @Select("""
        <script>
        SELECT m.biz_no AS biz_no, m.title, m.content, m.link, m.level,
               m.sender_id AS sender_id, m.sender_client AS sender_client,
               COUNT(*) AS recipient_count,
               SUM(CASE WHEN m.is_read = true THEN 1 ELSE 0 END) AS read_count,
               MIN(m.create_time) AS create_time
        FROM notify_message m
        WHERE m.deleted = false
          AND m.biz_type = 'manual'
          AND m.sender_client = #{query.senderClient}
          <if test="query.senderId != null">
              AND m.sender_id = #{query.senderId}
          </if>
          <if test="query.keyword != null and query.keyword != ''">
              AND m.title LIKE CONCAT('%', #{query.keyword}, '%')
          </if>
        GROUP BY m.biz_no, m.title, m.content, m.link, m.level, m.sender_id, m.sender_client
        ORDER BY MIN(m.create_time) DESC
        </script>
        """)
    Page<NotifyManualMessageResult> pageManualGroup(Page<NotifyManualMessageResult> page,
                                                     @Param("query") NotifyManualMessageQuery query);
}
