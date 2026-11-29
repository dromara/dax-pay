package cn.daxpay.open.payment.strategy.complaint;

import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.platform.core.exception.business.UnsupportedAbilityException;

import java.util.List;
import java.util.Set;

/// # 投诉抽象策略
///
/// 投诉是通道维度的可选能力, 一个通道可接入一个或多个投诉平台(通道 × 投诉平台两个正交维度);
/// 官方直连通道与聚合/三方转发通道共用本抽象。能力按平台声明:
/// 各通道 API 能力参差, 除 [#doSyncList] 必选外, 其余能力默认抛不支持异常,
/// 由通道策略按实际情况覆写并经 [#getAbilities] 声明能力集。
/// 策略为单例无状态, 通道凭证由策略实现内部按投诉单/渠道商户上下文组装。
///
/// 工厂按通道索引, 同通道只能有一个策略 Bean; 直连/服务商凭证差异在策略内部按 product 分流。
/// 本类刻意不实现 [cn.daxpay.open.payment.strategy.PaymentStrategy],
/// 避免被 [cn.daxpay.open.payment.strategy.PaymentStrategyFactory] 按产品扫入。
public abstract class AbsComplaintStrategy {

    /// 通道编码
    ///
    /// @return 通道编码, 如 alipay/wechat
    public abstract String getChannel();

    /// 声明本通道可接入的投诉平台集合(通道与平台为两个正交维度)
    ///
    /// @return 投诉平台集合, 空集表示该通道暂未接入任何投诉平台
    public abstract Set<ComplaintPlatformEnum> getPlatforms();

    /// 声明本通道在指定投诉平台下支持的投诉能力集合(前端操作按钮渲染依据)
    ///
    /// @param platform 投诉平台类型
    /// @return 能力集合, 默认空(该平台下仅同步, 只读展示)
    public Set<ComplaintAbility> getAbilities(ComplaintPlatformEnum platform) {
        return Set.of();
    }

    /// 校验通道在指定投诉平台下是否具备指定能力
    public boolean hasAbility(ComplaintPlatformEnum platform, ComplaintAbility ability) {
        return getAbilities(platform).contains(ability);
    }

    /// 拉取投诉增量(轮询任务统一调度, 时间窗由调用方给定, 通道自行分页拉全)
    ///
    /// @param context 同步上下文(渠道商户 + 时间窗)
    /// @return 标准化投诉单列表(含协商记录增量)
    public abstract List<ComplaintSyncBo> doSyncList(ComplaintSyncContext context);

    /// 按通道投诉单号回查单笔投诉并返回标准化结果(写入型能力, 不修改本地数据)
    ///
    /// 供投诉回调与未完结单刷新使用; 通道不支持时抛不支持异常, 调用方按能力集跳过。
    ///
    /// @param context 单笔同步上下文(渠道商户 + 通道投诉单号)
    /// @return 标准化投诉单(含协商记录增量), 通道侧已不存在时返回 null
    public ComplaintSyncBo doSyncOne(SingleComplaintContext context) {
        // 该通道暂不支持单笔投诉回查
        throw new UnsupportedAbilityException("pay.error.unsupportedAbility");
    }

    /// 回复留言(先经 [#doUploadImage] 取得凭证 ID 再提交)
    ///
    /// @param context 回复上下文
    public void doReply(ReplyContext context) {
        // 该通道暂不支持投诉回复
        throw new UnsupportedAbilityException("pay.error.unsupportedAbility");
    }

    /// 反馈完结
    ///
    /// @param context 完结上下文
    public void doFinish(FinishContext context) {
        // 该通道暂不支持投诉完结反馈
        throw new UnsupportedAbilityException("pay.error.unsupportedAbility");
    }

    /// 上传处理凭证图片
    ///
    /// @param context 上传上下文
    /// @return 通道侧凭证 ID(回复时引用)
    public String doUploadImage(UploadImageContext context) {
        // 该通道暂不支持上传投诉凭证图片
        throw new UnsupportedAbilityException("pay.error.unsupportedAbility");
    }

    /// 下载用户投诉图片(临时 media_id 代理拉取, 返回图片字节)
    ///
    /// @param context 下载上下文
    /// @return 图片字节流
    public byte[] doDownloadImage(DownloadImageContext context) {
        // 该通道暂不支持下载投诉图片
        throw new UnsupportedAbilityException("pay.error.unsupportedAbility");
    }
}
