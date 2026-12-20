package cn.daxpay.open.payment.strategy.pay;

import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Objects;

/// # 支付策略执行上下文(请求级,显式传参)
///
/// 持有单笔支付策略管线的"资金凭证 + 业务容器 + 通道配置 + 路由参数",
/// 每次支付/同步/关闭创建新实例,显式传递,不进 ThreadLocal。
///
/// close/sync 策略直接从本类读取路由参数(channelMchNo / capability / channelAppId / clientIp),
/// 这些字段由 service 层从容器提取后填入。
///
/// 与线程级身份上下文严格区分:
/// - 本类 = 请求级数据载体(函数传参)
/// - `common.context.PaymentContext` = 线程级身份(商户号)
@Getter
@Setter
@Accessors(chain = true)
public class PayStrategyContext {

    /// 资金交易凭证(记录本笔资金动作的状态与通道回执)
    private PayTrade trade;

    /// 普通支付业务容器(pay 流程查询/创建后填入; 重入读 payBody 用)
    private NormalPayOrder normalOrder;

    /// 普通支付请求参数(pay 流程必填;sync/close 流程可为空)
    private NormalPayParam payParam;

    /// 通道配置(doBeforePay 写入,doPay 读取;类型各通道不同)
    private Object channelConfig;

    /// 通道商户号(service 层从容器提取填入,供 close/sync 策略组装凭证)
    private String channelMchNo;

    /// 支付能力编码(service 层从容器提取填入,供 close/sync 策略组装凭证)
    private String capability;

    /// 通道应用 AppId(订单快照; close/sync 优先使用, 保证与下单同一 App)
    private String channelAppId;

    /// 通道解析前的原请求应用标识；新单未指定时为空串
    private String requestChannelAppId;

    /// 服务商签名应用与子商户应用，首单由策略回填，重入时使用订单快照
    private String spAppId;
    private String subAppId;

    /// 已恢复原支付单的应用快照。快照字段全空时也不能把续付视为新单。
    @Setter(AccessLevel.NONE)
    private boolean appSnapshotRestored;

    /// 通道预处理后再核对实际应用，禁止重新解析到其他应用后带着原订单继续支付。
    public boolean matchesResolvedApps(String actual, String sp, String sub) {
        return sameApp(payParam.getChannelAppId(), actual) && sameApp(spAppId, sp) && sameApp(subAppId, sub);
    }

    private static boolean sameApp(String left, String right) {
        return Objects.equals(left, right) || (StrUtil.isBlank(left) && StrUtil.isBlank(right));
    }

    /// 续付时固定签名及买家应用。支付宝签名身份不等于小程序，不能将无显式请求的签名应用当作买家应用。
    public void restoreApps(String requested, String actual, String sp, String sub) {
        appSnapshotRestored = true;
        requestChannelAppId = requested;
        channelAppId = actual;
        spAppId = sp;
        subAppId = sub;
        String input = requestChannelAppId;
        if (StrUtil.isBlank(input) && !ProductEnum.ALIPAY.getCode().equals(payParam.getProduct())
                && !ProductEnum.ALIPAY_ISV.getCode().equals(payParam.getProduct())) {
            input = actual;
        }
        payParam.setChannelAppId(StrUtil.isBlank(input) ? null : input);
    }

    /// 客户端 IP(service 层从容器提取填入,供 close/sync 策略使用)
    private String clientIp;

    @SuppressWarnings("unchecked")
    public <T> T getChannelConfig(Class<T> clazz) {
        return (T) channelConfig;
    }
}
