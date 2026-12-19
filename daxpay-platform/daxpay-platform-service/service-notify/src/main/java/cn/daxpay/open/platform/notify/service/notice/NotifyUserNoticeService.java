package cn.daxpay.open.platform.notify.service.notice;

import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.mybatisplus.base.MpIdEntity;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.notify.convert.notice.NotifyNoticeConvert;
import cn.daxpay.open.platform.notify.dao.message.NotifyMessageManager;
import cn.daxpay.open.platform.notify.dao.notice.NotifyNoticeManager;
import cn.daxpay.open.platform.notify.dao.notice.NotifyNoticeReadManager;
import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.entity.notice.NotifyNotice;
import cn.daxpay.open.platform.notify.entity.notice.NotifyNoticeRead;
import cn.daxpay.open.platform.notify.enums.NotifyAudienceEnum;
import cn.daxpay.open.platform.notify.enums.NotifyStatusEnum;
import cn.daxpay.open.platform.notify.enums.NotifyTypeEnum;
import cn.daxpay.open.platform.notify.param.notice.NotifyUserNoticeQuery;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeBriefResult;
import cn.daxpay.open.platform.notify.result.notice.NotifyUnreadCountResult;
import cn.daxpay.open.platform.notify.util.MarkdownRenderUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/// 用户端通知服务(未读数/列表/已读/清空)
///
/// 公告采用"广播 + 已读表"模型: 一条公告对全员可见, 单独维护用户阅读状态;
/// 个人消息采用"定向"模型, 直接带 user_id. 两类在铃铛中聚合展示.
///
/// 性能约定: 未读数与列表均在 SQL 端完成重活(count 反连接 / 摘要列查询 / 按当批公告 in 查回执),
/// 公告正文只有点开详情时才单条拉取并渲染, 避免公告量与用户回执量增大后铃铛链路被全量数据拖垮.
@Service
@AllArgsConstructor
public class NotifyUserNoticeService {

    private final NotifyNoticeManager noticeManager;

    private final NotifyNoticeReadManager readManager;

    private final NotifyMessageManager messageManager;

    /// 未读数(公告 + 个人消息)
    ///
    /// 公告未读在 SQL 端 count(可见条件 + NOT EXISTS 反连接阅读记录), 不再拉正文与全量回执到内存做差集.
    public NotifyUnreadCountResult unreadCount() {
        Long userId = SecurityUtil.getUserId();
        // 公告未读数(可见条件 + 无阅读记录, 与 list() 判定一致)
        int noticeUnread = (int) noticeManager.countVisibleUnread(userId, currentClientCode(), OffsetDateTime.now());
        // 个人消息未读数
        int messageUnread = (int) messageManager.countByUserAndUnread(userId);
        return new NotifyUnreadCountResult()
            .setNoticeCount(noticeUnread)
            .setMessageCount(messageUnread)
            .setTotal(noticeUnread + messageUnread);
    }

    /// 服务端分页，按登录用户和当前端过滤可见公告
    public PageResult<NotifyNoticeBriefResult> noticePage(PageParam pageParam, NotifyUserNoticeQuery query) {
        return toPageResult(noticeManager.pageForUser(boundedPage(pageParam), SecurityUtil.getUserId(),
                currentClientCode(), OffsetDateTime.now(), query));
    }

    /// 不复用旧版最近 100 条消息的铃铛列表，筛选条件在数据库分页之前应用
    public PageResult<NotifyNoticeBriefResult> messagePage(PageParam pageParam, NotifyUserNoticeQuery query) {
        return toPageResult(messageManager.pageForUser(boundedPage(pageParam), SecurityUtil.getUserId(), query));
    }

    /// 禁止负数页大小触发不分页查询
    private PageParam boundedPage(PageParam pageParam) {
        return new PageParam(Math.max(1, pageParam.getCurrent()), Math.clamp(pageParam.getSize(), 1, 100));
    }

    private PageResult<NotifyNoticeBriefResult> toPageResult(Page<NotifyNoticeBriefResult> page) {
        return new PageResult<NotifyNoticeBriefResult>().setCurrent(page.getCurrent()).setSize(page.getSize())
                .setTotal(page.getTotal()).setRecords(page.getRecords());
    }

    /// 保留旧客户端的数组契约
    /// 铃铛列表(可见公告 + 个人消息聚合)
    ///
    /// 支持按通知类型分桶查询: 为空返回公告与个人消息(公告在前), notice 只查公告, message 只查个人消息,
    /// 未知类型按空结果返回, 不抛异常(前端筛选参数错误时不打断铃铛展示).
    public List<NotifyNoticeBriefResult> list(NotifyUserNoticeQuery query) {
        Long userId = SecurityUtil.getUserId();

        String type = query.getType();
        // 空值=全部; 已知类型=只查对应分支; 未知类型两个分支都不查
        boolean includeNotice = StrUtil.isBlank(type) || NotifyTypeEnum.notice.getCode().equals(type);
        boolean includeMessage = StrUtil.isBlank(type) || NotifyTypeEnum.message.getCode().equals(type);
        if (!includeNotice && !includeMessage) {
            return new ArrayList<>();
        }

        List<NotifyNoticeBriefResult> list = new ArrayList<>();
        if (includeNotice) {
            // 可见公告(摘要查询, 不拉正文全文, 正文渲染收敛到详情接口)
            List<NotifyNotice> visibleNotices = noticeManager.listVisibleSummaries(currentClientCode(), OffsetDateTime.now());
            // 用户对当批公告的阅读记录(in 查询, 不再拉用户全量历史回执)
            List<NotifyNoticeRead> reads = readManager.findAllByUserAndNoticeIds(userId,
                visibleNotices.stream().map(MpIdEntity::getId).toList());
            Map<Long, NotifyNoticeRead> readMap = reads.stream()
                .collect(Collectors.toMap(NotifyNoticeRead::getNoticeId, Function.identity(), (a, b) -> a));

            // 组装公告
            for (NotifyNotice notice : visibleNotices) {
                NotifyNoticeBriefResult brief = NotifyNoticeConvert.CONVERT.toBrief(notice);
                NotifyNoticeRead read = readMap.get(notice.getId());
                // 有阅读记录视为已读
                brief.setIsRead(Objects.nonNull(read));
                list.add(brief);
            }
        }

        if (includeMessage) {
            // 个人消息(未删除且未撤回的全部展示, 已读后前端可删除)
            // 上限 100 条: 铃铛是"最近通知"视图, 消息量随业务事件增长后不加限会越拉越慢;
            // 更早的历史走通知中心分页(后续增项), 铃铛只保证近期事件可见.
            List<NotifyMessage> messages = messageManager.lambdaQuery()
                .eq(NotifyMessage::getUserId, userId)
                .eq(NotifyMessage::getRevoked, false)
                .likeRight(StrUtil.isNotBlank(query.getBizTypePrefix()), NotifyMessage::getBizType, query.getBizTypePrefix())
                .eq(StrUtil.isNotBlank(query.getLevel()), NotifyMessage::getLevel, query.getLevel())
                .orderByDesc(MpIdEntity::getId)
                .last("limit 100")
                .list();
            for (NotifyMessage message : messages) {
                list.add(NotifyNoticeConvert.CONVERT.convert(message));
            }
        }

        // 只看未读
        if (Boolean.TRUE.equals(query.getOnlyUnread())) {
            list = list.stream()
                .filter(b -> !Boolean.TRUE.equals(b.getIsRead()))
                .collect(Collectors.toList());
        }
        return list;
    }

    /// 查看单条详情(公告校验可见性并渲染HTML, 个人消息校验归属当前用户)
    ///
    /// 与列表隔离, 防 id 直连: 草稿/下线/未生效/已过期的公告、他人个人消息一律视为不存在.
    public NotifyNoticeBriefResult detail(String type, Long id) {
        Long userId = SecurityUtil.getUserId();
        if (NotifyTypeEnum.notice.getCode().equals(type)) {
            return detailNotice(id, userId);
        }
        if (NotifyTypeEnum.message.getCode().equals(type)) {
            return detailMessage(id, userId);
        }
        // 未知类型
        // 通知: 通知不存在
        throw new DataNotExistException("error.common.dataNotExist");
    }

    /// 公告详情(校验已发布且在生效期内, 渲染 Markdown 为 HTML, 填充当前用户阅读状态)
    ///
    /// 可见性校验含端级受众(audience 命中本端或全员), 运营内部公告不透出给商户端.
    private NotifyNoticeBriefResult detailNotice(Long id, Long userId) {
        NotifyNotice notice = requireVisibleNotice(id);
        NotifyNoticeBriefResult brief = NotifyNoticeConvert.CONVERT.toBrief(notice);
        // 服务端渲染 Markdown 正文为 HTML, 供前端直接展示
        brief.setHtmlContent(MarkdownRenderUtil.toHtml(notice.getContent()));
        brief.setIsRead(readManager.findByUserAndNotice(userId, id).isPresent());
        return brief;
    }

    /// 校验公告对当前用户可见并返回公告实体, 不可见时按"不存在"处理
    ///
    /// 可见性判定: 能找到 + 已发布 + 端级受众命中本端(或全员) + 当前时间在生效/过期窗口内.
    /// 详情与"标记已读"共用本方法, 避免两份判定各自演进后漂移.
    private NotifyNotice requireVisibleNotice(Long id) {
        NotifyNotice notice = noticeManager.findById(id)
            // 通知: 通知不存在
            .orElseThrow(() -> new DataNotExistException("error.notify.notice.notExist"));
        // 可见性校验: 与 list 的可见公告查询保持一致
        OffsetDateTime now = OffsetDateTime.now();
        boolean visible = NotifyStatusEnum.published.getCode().equals(notice.getStatus())
            && NotifyAudienceEnum.visible(notice.getAudience(), currentClientCode())
            && (Objects.isNull(notice.getEffectiveTime()) || !notice.getEffectiveTime().isAfter(now))
            && (Objects.isNull(notice.getExpireTime()) || notice.getExpireTime().isAfter(now));
        if (!visible) {
            throw new DataNotExistException("error.notify.notice.notExist");
        }
        return notice;
    }

    /// 个人消息详情(校验归属当前用户, 防越权查看他人消息)
    private NotifyNoticeBriefResult detailMessage(Long id, Long userId) {
        NotifyMessage message = messageManager.findById(id)
            .orElseThrow(() -> new DataNotExistException("error.common.dataNotExist"));
        if (!userId.equals(message.getUserId())) {
            // 通知: 通知不存在
            throw new DataNotExistException("error.common.dataNotExist");
        }
        return NotifyNoticeConvert.CONVERT.convert(message);
    }

    /// 标记单条已读
    @Transactional(rollbackFor = Exception.class)
    public void markRead(String type, Long id) {
        if (NotifyTypeEnum.notice.getCode().equals(type)) {
            markNoticeRead(id);
        } else if (NotifyTypeEnum.message.getCode().equals(type)) {
            markMessageRead(id);
        }
    }

    /// 清空(全部标记已读): 为所有可见公告批量补阅读记录, 个人消息置位 is_read, 已存在的静默跳过, 幂等
    @Transactional(rollbackFor = Exception.class)
    public void readAll() {
        Long userId = SecurityUtil.getUserId();
        OffsetDateTime now = OffsetDateTime.now();
        // 可见公告(摘要查询即可, 只需要 id)
        List<NotifyNotice> visibleNotices = noticeManager.listVisibleSummaries(currentClientCode(), now);
        List<NotifyNoticeRead> reads = new ArrayList<>(visibleNotices.size());
        for (NotifyNotice notice : visibleNotices) {
            NotifyNoticeRead read = new NotifyNoticeRead();
            read.setUserId(userId);
            read.setNoticeId(notice.getId());
            read.setReadTime(now);
            reads.add(read);
        }
        readManager.saveAllIgnoreConflict(reads);
        // 个人消息一并置为已读: 未读数含消息, 只清公告会导致角标无法归零
        messageManager.lambdaUpdate()
            .eq(NotifyMessage::getUserId, userId)
            .eq(NotifyMessage::getIsRead, false)
            .set(NotifyMessage::getIsRead, true)
            .set(NotifyMessage::getReadTime, now)
            .update();
    }

    /// 标记公告已读(upsert: 无记录则插入, 已有则更新, 唯一约束兜底并发)
    ///
    /// 先按详情同口径校验可见性, 防止对上线前的草稿、已下线/已过期/他端受众的公告 id 直连刷已读记录.
    private void markNoticeRead(Long noticeId) {
        Long userId = SecurityUtil.getUserId();
        requireVisibleNotice(noticeId);
        readManager.upsertRead(userId, noticeId, OffsetDateTime.now());
    }

    /// 标记个人消息已读(仅限归属当前用户的消息, 重复标记幂等)
    private void markMessageRead(Long messageId) {
        Long userId = SecurityUtil.getUserId();
        messageManager.lambdaUpdate()
            .eq(NotifyMessage::getId, messageId)
            .eq(NotifyMessage::getUserId, userId)
            .eq(NotifyMessage::getIsRead, false)
            .set(NotifyMessage::getIsRead, true)
            .set(NotifyMessage::getReadTime, OffsetDateTime.now())
            .update();
    }

    /// 当前登录用户的端编码(公告发布范围过滤用)
    ///
    /// 公告按端级受众下发, 缺该值时查询只会命中"全员"公告, 因此登录态下正常不为空;
    /// 异步/无会话场景返回 null 时退化为仅全员公告可见, 不抛异常.
    private String currentClientCode() {
        return SecurityUtil.getCurrentUser().map(user -> user.getClientCode()).orElse(null);
    }
}
