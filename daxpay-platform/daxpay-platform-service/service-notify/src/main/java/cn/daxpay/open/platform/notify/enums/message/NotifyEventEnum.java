package cn.daxpay.open.platform.notify.enums.message;

import cn.daxpay.open.platform.notify.enums.NotifySeverityEnum;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// 业务通知事件目录(硬编码)
///
/// 一条枚举即一个"可通知的业务事实": 谁该收到(targetType)、多重要(severity)、
/// 文案模板(命名占位符, 由渲染器替换)与各端跳转路径.
///
/// 模板使用**命名占位符** `{xxx}` 而非 MessageFormat 的 `{0}` 索引: 事件变量普遍 3~5 个且语义各异,
/// 索引位置强耦合调用方入参顺序, 增删变量时极易错位; 命名占位符缺失时保留原文并记告警, 不会渲染出错乱文案.
///
/// 跳转路径只落到已验证存在的列表/工作台页(路径取自 iam_perm_menu 种子), 不臆造详情深链:
/// 单据级深链需要目标页支持 query 打开详情, 属后续增项, 届时只需改本枚举的 link 字段.
@Getter
@RequiredArgsConstructor
public enum NotifyEventEnum {

    // ==================== 商户状态 ====================

    /// 商户启用
    mchEnabled("mch.enabled", "商户已启用",
        NotifyTargetTypeEnum.mchAll, NotifySeverityEnum.normal, "payment",
        "账户已启用",
        "您的商户「{mchName}」已启用，可正常登录与发起交易。",
        "/mch/info", "/payment/merchant/manage", 0),

    /// 商户停用
    mchDisabled("mch.disabled", "商户已停用",
        NotifyTargetTypeEnum.mchAll, NotifySeverityEnum.important, "payment",
        "账户已停用",
        "您的商户「{mchName}」已被停用，将无法登录与发起交易。原因：{reason}。如有疑问请联系平台。",
        "/mch/info", "/payment/merchant/manage", 0),

    // ==================== 交易 ====================

    /// 商户异步通知重试耗尽(平台与商户系统状态可能长期不一致)
    tradeNoticeExhausted("trade.notice.exhausted", "异步通知重试耗尽",
        NotifyTargetTypeEnum.mchAdmin, NotifySeverityEnum.important, "payment",
        "交易通知投递失败",
        "订单 {bizNo} 的通知（{eventName}）在重试 {retryCount} 次后仍未送达您的系统，请检查通知地址配置或手动补发通知。",
        "/mch/app", null, 0),

    /// 异常订单产生(运营视角: 通道证据与本地状态矛盾, 待人工核实)
    abnormalOrderCreatedAdmin("trade.abnormal.created.admin", "异常订单待核实",
        NotifyTargetTypeEnum.adminAll, NotifySeverityEnum.important, "payment",
        "异常订单待核实",
        "交易 {tradeNo}（商户 {mchNo}）出现异常：{abnormalType}，订单金额 {amount}，通道金额 {channelAmount}。请及时核实处置。",
        null, "/trade/abnormal-order", 0),

    /// 异常订单产生(商户视角: 交易状态与通道资金不一致, 平台正在核实)
    abnormalOrderCreatedMerchant("trade.abnormal.created.merchant", "交易异常待核实",
        NotifyTargetTypeEnum.mchAdmin, NotifySeverityEnum.important, "payment",
        "交易异常待核实",
        "您的交易 {tradeNo} 出现异常：{abnormalType}，订单金额 {amount}，通道金额 {channelAmount}。平台正在核实处理，如有疑问请联系平台。",
        "/trade/abnormal-order", null, 0),

    // ==================== 设备 ====================

    /// 虚拟设备被重新激活(已激活设备凭设备号再次激活即轮换凭证, 提示商户核查是否本人换机)
    ///
    /// 设备号单因子激活无法阻止他人用已知 SN 顶替在线设备, 该事件是事后可见提示(风险已接受, 不回收凭证);
    /// 首次激活不触发, 仅轮换前 secret 非空(设备此前已激活)时投递.
    /// 不按设备号幂等: 同一设备每次重新激活都要提示, 按 bizNo 去重会让后续顶替被永久吞掉(调用方不传 bizNo).
    virtualDeviceReactivated("device.virtual.reactivated", "虚拟设备被重新激活",
        NotifyTargetTypeEnum.mchAdmin, NotifySeverityEnum.important, "device",
        "虚拟设备被重新激活",
        "您的虚拟设备「{deviceNo}」于 {time} 在 IP {ip} 重新激活，原设备的播报凭证已失效。若非本人换机操作，请立即联系平台核查。",
        "/mch/device/virtual", "/device/virtual", 0);

    /// 事件码(业务侧与前端筛选共用, 全局唯一)
    private final String code;

    /// 中文名称(展示用)
    private final String name;

    /// 默认收件人类型
    private final NotifyTargetTypeEnum targetType;

    /// 消息级别
    private final NotifySeverityEnum severity;

    /// 来源模块(payment支付/device设备/system系统)
    private final String source;

    /// 标题模板
    private final String titleTemplate;

    /// 正文模板
    private final String contentTemplate;

    /// 商户端跳转路径(空=该端不适用)
    private final String linkMerchant;

    /// 运营端跳转路径(空=该端不适用)
    private final String linkAdmin;

    /// 聚合窗口(分钟), 0=不聚合
    ///
    /// 大于 0 时幂等键只精确到该时间窗, 同一窗口内的重复事件累加 biz_count 而不重复投递,
    /// 用于这类可能一分钟数十次的高频事件.
    private final int aggregateMinutes;

    /// 按事件码查找(未知码返回空, 调用方需容错)
    public static NotifyEventEnum findByCode(String code) {
        for (NotifyEventEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }

    /// 按端取跳转路径
    /// @param clientCode 端编码(admin/merchant)
    /// @return 跳转路径, 该端不适用时为空
    public String selectLink(String clientCode) {
        if (clientCode == null) {
            return null;
        }
        return switch (clientCode.toLowerCase()) {
            case "merchant" -> linkMerchant;
            case "admin" -> linkAdmin;
            default -> null;
        };
    }
}
