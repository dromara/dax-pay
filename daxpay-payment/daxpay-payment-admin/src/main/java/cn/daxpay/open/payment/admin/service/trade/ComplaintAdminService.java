package cn.daxpay.open.payment.admin.service.trade;

import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintReplyParam;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintUploadImageParam;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintNegoResult;
import cn.daxpay.open.payment.trade.complaint.result.ComplaintResult;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintService;
import cn.daxpay.open.payment.trade.complaint.service.ComplaintSyncService;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 投诉工单管理服务(运营端)
///
/// 运营端全量管理与代商户处理(回复/完结), 通道执行统一经投诉领域服务路由;
/// 操作人身份由领域服务从登录会话解析留痕。
@Service
@RequiredArgsConstructor
public class ComplaintAdminService {

    private final ComplaintService complaintService;
    private final ComplaintSyncService complaintSyncService;

    /// 分页
    public PageResult<ComplaintResult> page(PageParam pageParam, ComplaintQuery query) {
        return complaintService.page(pageParam, query);
    }

    /// 详情
    public ComplaintResult findById(Long id) {
        return complaintService.findById(id);
    }

    /// 协商时间线
    public List<ComplaintNegoResult> negotiationList(Long complaintId) {
        return complaintService.negotiationList(complaintId);
    }

    /// 回复留言(平台代商户)
    public void reply(ComplaintReplyParam param) {
        complaintService.reply(param.getId(), param.getContent(), param.getImageTokens());
    }

    /// 反馈完结
    public void finish(Long id) {
        complaintService.finish(id);
    }

    /// 上传处理凭证图片, 返回通道侧凭证 ID
    public String uploadImage(ComplaintUploadImageParam param) {
        return complaintService.uploadImage(param.getComplaintId(), param.getFileName(), param.getFileBase64());
    }

    /// 用户投诉图片代理下载
    public byte[] downloadImage(Long complaintId, String mediaId) {
        return complaintService.downloadImage(complaintId, mediaId);
    }

    /// 手动触发全量投诉同步(异步立即返回)
    ///
    /// 全量遍历渠道商户分钟级耗时, 不等待 HTTP 响应; 结果由 [ComplaintSyncService#syncAll] 记日志,
    /// 前端稍后刷新列表查看。
    @Async
    public void syncNow() {
        complaintSyncService.syncAll();
    }
}
