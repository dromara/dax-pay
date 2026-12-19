package cn.daxpay.open.platform.notify.dao.message;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import cn.daxpay.open.platform.notify.param.message.NotifyManualMessageQuery;
import cn.daxpay.open.platform.notify.result.message.NotifyManualMessageResult;
import cn.daxpay.open.platform.notify.result.message.NotifyMessageRecipientResult;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.daxpay.open.platform.notify.param.notice.NotifyUserNoticeQuery;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeBriefResult;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

/// 个人消息
@Repository
@AllArgsConstructor
public class NotifyMessageManager extends BaseManager<NotifyMessageMapper, NotifyMessage> {

    /// 通知中心分页，接收人取自登录上下文
    public Page<NotifyNoticeBriefResult> pageForUser(PageParam pageParam, Long userId,
                                                     NotifyUserNoticeQuery query) {
        return baseMapper.pageForUser(MpUtil.getMpPage(pageParam), userId, query);
    }

    /// 运营事件中心按个人消息行分页，事件码来自服务端目录。仅取核对字段，不查正文、链接及幂等键。
    public Page<NotifyMessage> pageEventDelivery(PageParam pageParam, NotifyEventEnum event, String bizNo,
                                                 Long userId, String readState) {
        return lambdaQuery()
            .select(NotifyMessage::getId, NotifyMessage::getBizNo, NotifyMessage::getUserId,
                NotifyMessage::getClientCode, NotifyMessage::getBizCount, NotifyMessage::getCreateTime,
                NotifyMessage::getIsRead, NotifyMessage::getReadTime, NotifyMessage::getRevoked)
            .eq(NotifyMessage::getBizType, event.getCode())
            .isNull(NotifyMessage::getSenderId)
            .isNull(NotifyMessage::getSenderClient)
            .eq(bizNo != null, NotifyMessage::getBizNo, bizNo)
            .eq(userId != null, NotifyMessage::getUserId, userId)
            .eq("read".equals(readState), NotifyMessage::getIsRead, true)
            .eq("unread".equals(readState), NotifyMessage::getIsRead, false)
            .isNull("unknown".equals(readState), NotifyMessage::getIsRead)
            .orderByDesc(NotifyMessage::getId)
            .page(MpUtil.getMpPage(pageParam, NotifyMessage.class));
    }

    /// 统计用户未读个人消息数(SQL 端 count, 不拉全量行到内存取 size; 排除已撤回)
    public long countByUserAndUnread(Long userId) {
        return lambdaQuery()
            .eq(NotifyMessage::getUserId, userId)
            .eq(NotifyMessage::getIsRead, false)
            .eq(NotifyMessage::getRevoked, false)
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

    /// 收件人明细分页(按批次号下钻)
    public Page<NotifyMessageRecipientResult> pageRecipientDetail(PageParam pageParam, String bizNo, String readState) {
        Page<NotifyMessageRecipientResult> page = MpUtil.getMpPage(pageParam);
        return baseMapper.pageRecipientDetail(page, bizNo, readState);
    }

    /// 按批次号取批次内任意一行(批次存在性与属性校验用)
    ///
    /// 同一批次号的全部行由一次发送写入, 共享 biz_type/sender_client 等批次属性, 取任意一行即可代表批次.
    public NotifyMessage findAnyByBizNo(String bizNo) {
        return lambdaQuery()
            .eq(NotifyMessage::getBizNo, bizNo)
            .last("limit 1")
            .one();
    }

    /// 整批撤回(按批次号对全部收件人行打撤回标记)
    ///
    /// 软口径: 只置 revoked 不删行, 收件人侧被过滤隐藏, 台账与收件人明细保持可查可审计; 重复撤回幂等.
    public void revokeByBizNo(String bizNo) {
        lambdaUpdate()
            .eq(NotifyMessage::getBizNo, bizNo)
            .set(NotifyMessage::getRevoked, true)
            .update();
    }
}
