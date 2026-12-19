package cn.daxpay.open.channel.wechat.strategy.isv.pay;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvConfigAssembler;
import cn.daxpay.open.channel.wechat.service.payment.isv.WechatIsvPayService;
import cn.daxpay.open.payment.common.util.PayAttachSupport;
import cn.daxpay.open.payment.strategy.pay.AbsNormalPayStrategy;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 微信服务商支付策略
///
/// 微信服务商模式(ProductEnum.WECHAT_ISV)下发起支付的具体执行策略。
/// 配置组装在 [#doBeforePay] 阶段完成(委托 [WechatIsvConfigAssembler]), 支付执行委托给 [WechatPayService]。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatIsvPayStrategy extends AbsNormalPayStrategy {

    private final WechatIsvPayService wechatIsvPayService;
    private final WechatIsvConfigAssembler wechatIsvConfigAssembler;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.WECHAT_ISV;
    }

    /// 支付前预处理: 校验微信专属参数长度, 从请求参数读取通道路由参数, 组装服务商通道凭证写入上下文
    /// 校验或配置缺失在此阶段抛异常, fail-fast, 不会进入 doPay, 也不会留下失败单
    @Override
    public void doBeforePay(PayStrategyContext context) {
        NormalPayParam payParam = context.getPayParam();
        // 附加参数: 平台允许500字符但微信限128, 建单前按同口径拦截(通道侧 pay() 保留一次校验做纵深防御)
        PayAttachSupport.validateWechatAttach(payParam.getAttach());
        boolean replay = StrUtil.isNotBlank(context.getChannelAppId());
        WechatSdkCredential credential = wechatIsvConfigAssembler.buildPayConfig(
                payParam.getMchNo(), payParam.getChannelMchNo(), payParam.getCapability(),
                replay ? context.getChannelAppId() : payParam.getChannelAppId(), replay,
                context.getSpAppId(), context.getSubAppId());
        context.setSpAppId(credential.getWxAppId());
        context.setSubAppId(credential.getSubAppId());
        context.setChannelConfig(credential);
        // 回填实际使用的通道应用: 优先 sub_appid(与 openId 绑定侧), 否则 sp_appid
        payParam.setChannelAppId(StrUtil.blankToDefault(
                credential.getSubAppId(), credential.getWxAppId()));
    }

    @Override
    public PayTradeResultBo doPay(PayStrategyContext context) {
        // 直接使用 doBeforePay 预组装的服务商通道凭证
        WechatSdkCredential credential = context.getChannelConfig(WechatSdkCredential.class);
        return wechatIsvPayService.pay(context.getTrade(), context.getPayParam(), credential);
    }
}
