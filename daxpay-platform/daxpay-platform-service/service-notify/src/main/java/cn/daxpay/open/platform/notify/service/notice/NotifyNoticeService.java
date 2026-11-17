package cn.daxpay.open.platform.notify.service.notice;

import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.notify.convert.notice.NotifyNoticeConvert;
import cn.daxpay.open.platform.notify.dao.notice.NotifyNoticeManager;
import cn.daxpay.open.platform.notify.dao.notice.NotifyNoticeReadManager;
import cn.daxpay.open.platform.notify.entity.notice.NotifyNotice;
import cn.daxpay.open.platform.notify.enums.NotifyAudienceEnum;
import cn.daxpay.open.platform.notify.enums.NotifySeverityEnum;
import cn.daxpay.open.platform.notify.enums.NotifyStatusEnum;
import cn.daxpay.open.platform.notify.param.notice.NotifyNoticeParam;
import cn.daxpay.open.platform.notify.param.notice.NotifyNoticeQuery;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeReadDetailResult;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeReadStatResult;
import cn.daxpay.open.platform.notify.result.notice.NotifyNoticeResult;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Objects;

/// 公告管理端服务(发布/编辑/下线/分页/详情/已读回执)
@Service
@AllArgsConstructor
public class NotifyNoticeService {

    private final NotifyNoticeManager noticeManager;

    private final NotifyNoticeReadManager readManager;

    private final NotifySseService sseService;

    /// 新建公告(默认草稿状态, 通过发布接口上线)
    @Transactional(rollbackFor = Exception.class)
    public NotifyNoticeResult add(NotifyNoticeParam param) {
        NotifyNotice notice = NotifyNoticeConvert.CONVERT.convert(param);
        // 重要程度默认普通
        if (Objects.isNull(notice.getSeverity())) {
            notice.setSeverity(NotifySeverityEnum.normal.getCode());
        }
        // 置顶默认否
        if (Objects.isNull(notice.getIsTop())) {
            notice.setIsTop(false);
        }
        // 发布范围默认全员(存量与未显式传值的场景保持"全部可见"行为不变)
        if (StrUtil.isBlank(notice.getAudience())) {
            notice.setAudience(NotifyAudienceEnum.all.getCode());
        }
        // 新建默认草稿
        notice.setStatus(NotifyStatusEnum.draft.getCode());
        noticeManager.save(notice);
        return notice.toResult();
    }

    /// 编辑公告(允许编辑已发布, 状态与已读记录不变)
    @Transactional(rollbackFor = Exception.class)
    public NotifyNoticeResult update(NotifyNoticeParam param) {
        NotifyNotice notice = noticeManager.findById(param.getId())
            .orElseThrow(() -> new DataNotExistException("error.notify.notice.notExist"));
        NotifyNoticeConvert.CONVERT.copy(param, notice);
        noticeManager.updateById(notice);
        return notice.toResult();
    }

    /// 删除公告(逻辑删除)
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (!noticeManager.existedById(id)) {
            // 通知: 通知不存在
            throw new DataNotExistException("error.notify.notice.notExist");
        }
        noticeManager.deleteById(id);
    }

    /// 发布公告(草稿 -> 发布)
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id) {
        NotifyNotice notice = noticeManager.findById(id)
            .orElseThrow(() -> new DataNotExistException("error.notify.notice.notExist"));
        notice.setStatus(NotifyStatusEnum.published.getCode());
        noticeManager.updateById(notice);
        pushPublished(notice);
    }

    /// 下线公告(发布 -> 下线, 已读记录保留)
    @Transactional(rollbackFor = Exception.class)
    public void offline(Long id) {
        NotifyNotice notice = noticeManager.findById(id)
            .orElseThrow(() -> new DataNotExistException("error.notify.notice.notExist"));
        notice.setStatus(NotifyStatusEnum.offline.getCode());
        noticeManager.updateById(notice);
    }

    /// 发布后的实时推送
    ///
    /// 只推给该公告对其可见的端, 避免运营内部公告跨端下发给商户.
    private void pushPublished(NotifyNotice notice) {
        sseService.publishToAudience(notice.getAudience(), Map.of(
            "type", "notice",
            "event", "published",
            "id", notice.getId(),
            "audience", notice.getAudience() == null ? "" : notice.getAudience(),
            "title", Objects.isNull(notice.getTitle()) ? "" : notice.getTitle()
        ));
    }

    /// 查询公告详情
    public NotifyNoticeResult findById(Long id) {
        return noticeManager.findById(id)
            .map(NotifyNotice::toResult)
            .orElseThrow(DataNotExistException::new);
    }

    /// 分页查询
    public PageResult<NotifyNoticeResult> page(PageParam pageParam, NotifyNoticeQuery query) {
        return MpUtil.toPageResult(noticeManager.page(pageParam, query));
    }

    /// 商户端分页查询(仅当前时间在生效/过期窗口内的已发布公告)
    public PageResult<NotifyNoticeResult> pagePublished(PageParam pageParam) {
        return MpUtil.toPageResult(
            noticeManager.pagePublishedForClient(pageParam, NotifyAudienceEnum.merchant.getCode()));
    }

    /// 商户端公告详情(仅发布中且在生效时间窗内, 草稿/下线/过期视为不存在)
    public NotifyNoticeResult findVisibleById(Long id) {
        return noticeManager.findVisibleByIdForClient(id, NotifyAudienceEnum.merchant.getCode())
            .map(NotifyNotice::toResult)
            .orElseThrow(() -> new DataNotExistException("error.notify.notice.notExist"));
    }

    /// 公告已读回执统计(应读/已读/忽略/未读)
    ///
    /// 口径与公告可见性同源: 应读集合按 audience 实时解析,
    /// 因此已读与忽略恒为应读的子集, 不会出现"已读超过应读"的荒谬数字.
    public NotifyNoticeReadStatResult readStat(Long id) {
        NotifyNotice notice = noticeManager.findById(id)
            .orElseThrow(() -> new DataNotExistException("error.notify.notice.notExist"));
        NotifyNoticeReadStatResult result = readManager.statRead(id, audienceOf(notice));
        long expect = nullToZero(result.getExpectCount());
        long read = nullToZero(result.getReadCount());
        long ignored = nullToZero(result.getIgnoredCount());
        return result.setUnreadCount(Math.max(0L, expect - read - ignored));
    }

    /// 公告已读回执明细分页
    ///
    /// 明细是查询结果而非实体(不实现 ToResult), 因此手工装配 PageResult, 不走实体转换.
    /// @param id        公告主键
    /// @param readState 筛选: read已读/unread未读/ignored忽略, 为空返回全部
    public PageResult<NotifyNoticeReadDetailResult> readPage(PageParam pageParam, Long id, String readState) {
        NotifyNotice notice = noticeManager.findById(id)
            .orElseThrow(() -> new DataNotExistException("error.notify.notice.notExist"));
        Page<NotifyNoticeReadDetailResult> page = readManager.pageReadDetail(pageParam, id,
            audienceOf(notice), readState);
        return new PageResult<NotifyNoticeReadDetailResult>()
            .setSize(page.getSize())
            .setCurrent(page.getCurrent())
            .setTotal(page.getTotal())
            .setRecords(page.getRecords());
    }

    /// 公告受众编码(存量数据未写 audience 时按全员处理, 与新增时的默认值一致)
    private String audienceOf(NotifyNotice notice) {
        return StrUtil.blankToDefault(notice.getAudience(), NotifyAudienceEnum.all.getCode());
    }

    /// 空计数归零(SQL 聚合在空集合下可能返回 null)
    private long nullToZero(Long value) {
        return value == null ? 0L : value;
    }
}
