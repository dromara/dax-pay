package cn.daxpay.open.channel.alipay.strategy.isv.pay;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import cn.daxpay.open.channel.alipay.service.isv.AlipayIsvConfigAssembler;
import cn.daxpay.open.channel.alipay.service.payment.pay.AlipayPayService;
import cn.daxpay.open.payment.strategy.pay.PayStrategyContext;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.strategy.pay.AbsNormalPayStrategy;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.GatewayOpenIdAuthStore;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 支付宝服务商支付策略
///
/// 支付宝服务商模式(ProductEnum.ALIPAY_ISV)下发起支付的具体执行策略。
/// 配置组装(含应用授权令牌)在 [#doBeforePay] 阶段完成(委托 [AlipayIsvConfigAssembler]), 支付执行委托给 [AlipayPayService]。
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayIsvPayStrategy extends AbsNormalPayStrategy {

    private final AlipayPayService alipayPayService;
    private final AlipayIsvConfigAssembler alipayIsvConfigAssembler;
    private final GatewayOpenIdAuthStore authStore;

    @Override
    public ProductEnum getProduct() {
        return ProductEnum.ALIPAY_ISV;
    }

    /// 支付前预处理: 组装服务商模式通道凭证(含应用授权令牌)写入上下文
    /// 配置缺失在此阶段抛异常, fail-fast, 不会进入 doPay
    @Override
    public void doBeforePay(PayStrategyContext context) {
        // 路由已落定通道商户号(直接指定/路由模式均回填), 凭证按该通道商户精确定位授权绑定
        NormalPayParam param = context.getPayParam();
        AlipaySdkCredential credential = StrUtil.isBlank(context.getSpAppId())
                ? alipayIsvConfigAssembler.buildConfig(param.getMchNo(), param.getChannelMchNo())
                : alipayIsvConfigAssembler.buildOrderConfig(param.getMchNo(), param.getChannelMchNo(), context.getSpAppId());
        if (PayMethodEnum.ALIPAY_JSAPI.getCode().equals(StrUtil.blankToDefault(param.getMethod(), param.getCapability()))) {
            String buyer = context.getSubAppId();
            if (StrUtil.isNotBlank(buyer)) {
                param.setChannelAppId(buyer);
            }
            resolveMiniAppId(param, credential);
            param.setChannelAppId(credential.getMiniAppId());
            context.setSubAppId(credential.getMiniAppId());
        }
        context.setSpAppId(credential.getAliAppId());
        context.setChannelConfig(credential);
    }

    /// 服务商应用负责签名，买家小程序 op_app_id 仅用于 JSAPI，不改变服务商身份。
    void resolveMiniAppId(NormalPayParam param, AlipaySdkCredential credential) {
        if (!PayMethodEnum.ALIPAY_JSAPI.getCode().equals(StrUtil.blankToDefault(param.getMethod(), param.getCapability()))) {
            return;
        }
        String appId = param.getChannelAppId();
        if (StrUtil.isBlank(appId)) {
            appId = authStore.findAlipayMiniApp(param.getOpenId())
                    // 未取得买家小程序应用，请显式指定 channelAppId
                    .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                            "error.payment.alipayMini.missingAppId"));
        }
        credential.setMiniAppId(appId);
    }

    @Override
    public PayTradeResultBo doPay(PayStrategyContext context) {
        // 直接使用 doBeforePay 预组装的通道凭证
        AlipaySdkCredential credential = (AlipaySdkCredential) context.getChannelConfig();
        return alipayPayService.pay(context.getTrade(), context.getPayParam(), credential);
    }
}
