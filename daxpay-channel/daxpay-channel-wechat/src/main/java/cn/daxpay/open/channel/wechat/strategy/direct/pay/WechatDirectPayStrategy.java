package cn.daxpay.open.channel.wechat.strategy.direct.pay;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.service.direct.WechatDirectConfigAssembler;
import cn.daxpay.open.channel.wechat.service.payment.pay.WechatPayService;
import cn.daxpay.open.payment.common.util.PayAttachSupport;
import cn.daxpay.open.payment.strategy.pay.AbsNormalPayStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 微信直连支付策略
///
/// 微信直连模式(ProductEnum.WECHAT_PAY)下发起支付的具体执行策略。
/// 配置组装在 [#doBeforePay] 阶段完成(委托 [WechatDirectConfigAssembler]), 支付执行委托给 [WechatPayService]。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatDirectPayStrategy extends AbsNormalPayStrategy {

    private final WechatPayService wechatPayService;
    private final WechatDirectConfigAssembler wechatDirectConfigAssembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.WECHAT_PAY;
    }

    /// 支付前预处理: 校验微信专属参数长度, 从请求参数读取通道路由参数, 组装直连通道凭证写入上下文
    /// 校验或配置缺失在此阶段抛异常, fail-fast, 不会进入 doPay, 也不会留下失败单
    @Override
    public void doBeforePay(PayStrategyContext context) {
        NormalPayParam payParam = context.getPayParam();
        // 附加参数: 平台允许500字符但微信限128, 建单前按同口径拦截(通道侧 pay() 保留一次校验做纵深防御)
        PayAttachSupport.validateWechatAttach(payParam.getAttach());
        // 组装直连通道凭证(只依赖请求参数, 订单尚未创建)
        WechatSdkCredential credential = wechatDirectConfigAssembler.buildConfig(
                payParam.getMchNo(), payParam.getChannelMchNo(), payParam.getCapability(),
                payParam.getChannelAppId());
        context.setChannelConfig(credential);
        // 回填实际使用的通道应用 AppId, 供 createOrder 落库
        payParam.setChannelAppId(credential.getWxAppId());
    }

    @Override
    public PayTradeResultBo doPay(PayStrategyContext context) {
        // 直接使用 doBeforePay 预组装的通道凭证
        WechatSdkCredential credential = context.getChannelConfig(WechatSdkCredential.class);
        return wechatPayService.pay(context.getTrade(), context.getPayParam(), credential);
    }
}
