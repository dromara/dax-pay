package cn.daxpay.open.platform.notify.dao.notice;

import cn.daxpay.open.platform.common.mybatisplus.base.MpIdEntity;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.notify.entity.notice.NotifyNotice;
import cn.daxpay.open.platform.notify.enums.NotifyAudienceEnum;
import cn.daxpay.open.platform.notify.enums.NotifyStatusEnum;
import cn.daxpay.open.platform.notify.param.notice.NotifyNoticeQuery;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.daxpay.open.platform.notify.param.notice.NotifyUserNoticeQuery;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeBriefResult;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/// 公告
@Repository
@AllArgsConstructor
public class NotifyNoticeManager extends BaseManager<NotifyNoticeMapper, NotifyNotice> {

    /// 通知中心分页，接收人取自登录上下文
    public Page<NotifyNoticeBriefResult> pageForUser(PageParam pageParam, Long userId,
                                                     String clientCode, OffsetDateTime now, NotifyUserNoticeQuery query) {
        return baseMapper.pageForUser(MpUtil.getMpPage(pageParam), userId, NotifyAudienceEnum.normalize(clientCode), now, query);
    }

    /// 统计用户未读的可见公告数(SQL 端 count + NOT EXISTS 反连接, 不拉正文与回执)
    public long countVisibleUnread(Long userId, String clientCode, OffsetDateTime now) {
        return baseMapper.countVisibleUnread(userId, NotifyAudienceEnum.normalize(clientCode), now);
    }

    /// 查询当前可见公告的摘要列表(不拉正文全文, 内容截取为摘要)
    public List<NotifyNotice> listVisibleSummaries(String clientCode, OffsetDateTime now) {
        return baseMapper.listVisibleSummaries(NotifyAudienceEnum.normalize(clientCode), now);
    }

    /// 管理端分页查询
    public Page<NotifyNotice> page(PageParam pageParam, NotifyNoticeQuery query) {
        Page<NotifyNotice> mpPage = MpUtil.getMpPage(pageParam);
        return lambdaQuery()
            .like(StrUtil.isNotBlank(query.getTitle()), NotifyNotice::getTitle, query.getTitle())
            .eq(StrUtil.isNotBlank(query.getStatus()), NotifyNotice::getStatus, query.getStatus())
            .eq(StrUtil.isNotBlank(query.getSeverity()), NotifyNotice::getSeverity, query.getSeverity())
            .orderByDesc(NotifyNotice::getIsTop)
            .orderByDesc(MpIdEntity::getId)
            .page(mpPage);
    }

    /// 指定端分页查询(仅当前时间在生效/过期窗口内的已发布公告)
    ///
    /// @param clientCode 端编码(admin/merchant, 大小写不敏感), 决定 `audience` 可见范围
    public Page<NotifyNotice> pagePublishedForClient(PageParam pageParam, String clientCode) {
        Page<NotifyNotice> mpPage = MpUtil.getMpPage(pageParam);
        return visibleScope(clientCode)
            .orderByDesc(NotifyNotice::getIsTop)
            .orderByDesc(MpIdEntity::getId)
            .page(mpPage);
    }

    /// 指定端详情查询(仅当前时间在生效/过期窗口内的已发布公告, 草稿/下线/过期返回空)
    ///
    /// @param id         公告主键
    /// @param clientCode 端编码(admin/merchant, 大小写不敏感), 决定 `audience` 可见范围
    public Optional<NotifyNotice> findVisibleByIdForClient(Long id, String clientCode) {
        return visibleScope(clientCode)
            .eq(MpIdEntity::getId, id)
            .oneOpt();
    }

    /// 端可见范围条件: 已发布 且 当前时间在 [生效时间, 过期时间) 窗口内(为空表示不限制)
    /// 且发布范围对该端可见(全员 或 该端专属); 其余端的受众公告不出现在本端工作台.
    ///
    /// @param clientCode 端编码(admin/merchant), 与 [NotifyAudienceEnum] 的编码同域(大小写不敏感);
    ///                   为空时退化为仅全员公告可见(与 SQL 端 audience = NULL 不匹配的语义一致)
    private LambdaQueryChainWrapper<NotifyNotice> visibleScope(String clientCode) {
        String audienceCode = NotifyAudienceEnum.normalize(clientCode);
        OffsetDateTime now = OffsetDateTime.now();
        return lambdaQuery()
            .eq(NotifyNotice::getStatus, NotifyStatusEnum.published.getCode())
            .and(w -> w.eq(NotifyNotice::getAudience, NotifyAudienceEnum.all.getCode())
                .or()
                .eq(audienceCode != null, NotifyNotice::getAudience, audienceCode))
            .and(w -> w.isNull(NotifyNotice::getEffectiveTime)
                .or()
                .le(NotifyNotice::getEffectiveTime, now))
            .and(w -> w.isNull(NotifyNotice::getExpireTime)
                .or()
                .gt(NotifyNotice::getExpireTime, now));
    }
}
