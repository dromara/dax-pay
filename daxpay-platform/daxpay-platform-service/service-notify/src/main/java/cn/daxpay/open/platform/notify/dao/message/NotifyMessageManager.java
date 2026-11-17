package cn.daxpay.open.platform.notify.dao.message;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.param.message.NotifyManualMessageQuery;
import cn.daxpay.open.platform.notify.result.message.NotifyManualMessageResult;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

/// 个人消息
@Repository
@AllArgsConstructor
public class NotifyMessageManager extends BaseManager<NotifyMessageMapper, NotifyMessage> {

    /// 统计用户未读个人消息数(SQL 端 count, 不拉全量行到内存取 size)
    public long countByUserAndUnread(Long userId) {
        return lambdaQuery()
            .eq(NotifyMessage::getUserId, userId)
            .eq(NotifyMessage::getIsRead, false)
            .count();
    }

    /// 批量插入个人消息, 幂等键冲突静默跳过(普通事件)
    /// @return 实际插入行数(冲突行不计)
    public int saveIgnoreConflict(List<NotifyMessage> rows) {
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        // 手写 SQL 不经过 MyBatis-Plus 的字段填充, 主键与创建时间在此补齐
        OffsetDateTime now = OffsetDateTime.now();
        for (NotifyMessage row : rows) {
            row.setId(IdUtil.getSnowflakeNextId());
            row.setCreateTime(now);
        }
        return baseMapper.insertIgnoreConflict(rows);
    }

    /// 批量插入个人消息, 幂等键冲突时累加聚合计数(高频聚合事件)
    /// @return 受影响行数(新增与累加均计入)
    public int upsertAggregateCount(List<NotifyMessage> rows) {
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        OffsetDateTime now = OffsetDateTime.now();
        for (NotifyMessage row : rows) {
            row.setId(IdUtil.getSnowflakeNextId());
            row.setCreateTime(now);
        }
        return baseMapper.upsertAggregateCount(rows);
    }

    /// 手工消息台账分页(按发送批次聚合)
    public Page<NotifyManualMessageResult> pageManualGroup(PageParam pageParam, NotifyManualMessageQuery query) {
        Page<NotifyManualMessageResult> page = MpUtil.getMpPage(pageParam);
        return baseMapper.pageManualGroup(page, query);
    }
}
