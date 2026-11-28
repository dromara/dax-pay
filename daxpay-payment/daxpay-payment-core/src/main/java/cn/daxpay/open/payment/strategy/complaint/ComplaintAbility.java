package cn.daxpay.open.payment.strategy.complaint;

/// # 投诉能力枚举
///
/// 各通道投诉 API 能力参差(官方通道全能力, 三方机构多为只读转发),
/// 通道策略通过 [AbsComplaintStrategy#getAbilities] 声明支持的能力集合,
/// 前端按能力集渲染操作按钮, 未声明的能力调用时抛不支持异常。
/// 不含实时详情能力: 详情统一读本地同步快照, 无通道实时查询路径。
public enum ComplaintAbility {

    /// 同步投诉单列表(轮询增量, 全部通道必选)
    SYNC,

    /// 回复留言(含图片凭证)
    REPLY,

    /// 反馈完结
    FINISH,

    /// 上传处理凭证图片
    UPLOAD,

    /// 下载用户投诉图片(临时 media_id 代理拉取)
    IMAGE
}
