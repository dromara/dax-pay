package cn.daxpay.open.channel.leshua.service.payment;

import cn.daxpay.open.channel.leshua.client.LeshuaChannelClient;
import cn.daxpay.open.channel.leshua.client.credential.LeshuaSdkCredential;
import cn.daxpay.open.channel.leshua.client.enums.LeshuaPayBodyType;
import cn.daxpay.open.channel.leshua.client.enums.LeshuaPayMethod;
import cn.daxpay.open.channel.leshua.client.req.LeshuaPayReq;
import cn.daxpay.open.channel.leshua.client.resp.LeshuaPayResp;
import cn.daxpay.open.channel.leshua.strategy.product.LeshuaProductStrategy;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.strategy.ProductStrategySupport;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.enums.unipay.PayBodyTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Objects;

/// # 乐刷服务商支付执行业务服务
///
/// 通过 [LeshuaChannelClient] 调用子应用 dax-pay-channel-two 完成乐刷支付下单。
/// 请求构建、响应解析全部在本类中完成。
///
/// 乐刷聚合通道: 通过 `pay_way`(底层渠道: 微信/支付宝/云闪付) + `jspay_flag`(支付形态: 扫码/JSAPI/H5/小程序) 组合决定路由。
@lombok.extern.slf4j.Slf4j
@Service
@RequiredArgsConstructor
public class LeshuaPayService {

    private final LeshuaChannelClient leshuaChannelClient;
    private final PlatformUrlConfigService platformUrlConfigService;
    private final WxAppFacade wxAppFacade;
    private final LeshuaProductStrategy productStrategy;

    /// 执行乐刷支付
    public PayTradeResultBo pay(PayTrade order, NormalPayParam payParam, LeshuaSdkCredential credential) {
        // 平台支付方式 → 乐刷三要素(method + payWay + jspayFlag + bodyType)
        MethodMapping mapping = mapMethod(payParam.getMethod());

        // 构建请求
        LeshuaPayReq req = new LeshuaPayReq();
        // 使用支付交易号作为商户订单号透传给乐刷, 回调时凭此反查 PayTrade
        req.setOutTradeNo(order.getTradeNo());
        req.setAmount(payParam.getAmount());
        req.setTitle(payParam.getTitle());
        req.setDescription(payParam.getDescription());
        req.setMethod(mapping.method);
        req.setPayWay(mapping.payWay);
        req.setJspayFlag(mapping.jspayFlag);
        req.setPayBodyType(mapping.bodyType);
        // 通道专属参数透传
        req.setOpenId(payParam.getOpenId());
        req.setAuthCode(payParam.getAuthCode());
        req.setClientIp(payParam.getClientIp());
        req.setNotifyUrl(this.buildNotifyUrl(order, payParam.getChannelMchNo()));
        req.setCredential(credential);
        // 微信 JSAPI/小程序支付需 appid(乐刷 get_tdcode WXZF 场景, 拉起微信收银台);
        // 该 appid 已在 doBeforePay 阶段严格解析并回填 channelAppId(未绑定微信应用在建单前即失败),
        // 此处直接取回填值, 不再重复解析; 付款码支付据 authCode 自动识别底层渠道, 无需 appid
        if (isWechatJsapiOrMini(payParam.getMethod())) {
            req.setWxAppId(payParam.getChannelAppId());
        }

        // 调用子应用
        DaxResult<LeshuaPayResp> result = leshuaChannelClient.pay(req);
        // 子应用返回"结果未知"(上游通道连接中断/读超时): 保持 PROCESSING 交由定时同步查单纠正,
        // 避免误判 FAIL 导致资金悬挂
        if (result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.leshua.payFailed", result.getMsg());
        }

        return toPayResult(result.getData());
    }

    /// 严格解析微信应用并回填 channelAppId(仅微信 JSAPI/小程序支付), 供 doBeforePay 在建单前校验绑定
    ///
    /// 解析顺序与 [WxAppFacade#resolve] 一致: 显式 channelAppId → 通道商户能力绑定(仅商户档) → 产品级平台默认应用;
    /// 两档均未命中时抛绑定指引异常, 保证「未绑定微信应用」在建单前失败(不再等到建单后调通道才报错)。
    /// 解析结果回填 [NormalPayParam#channelAppId], 供 doPay 上送子应用、订单落库与风控 openId 名单匹配。
    ///
    /// @param payParam 支付参数(路由已落定 product/channelMchNo/capability, channelAppId 回填后供子应用上送)
    public void resolveWxAppIfRequired(NormalPayParam payParam) {
        // 仅微信 JSAPI/小程序(乐刷 get_tdcode WXZF)需要 appid, 付款码/支付宝/云闪付不解析
        if (!isWechatJsapiOrMini(payParam.getMethod())) {
            return;
        }
        if (StrUtil.isNotBlank(payParam.getChannelAppId())) {
            return;
        }
        WxAppView wxApp = wxAppFacade.resolve(
                payParam.getMchNo(), payParam.getChannelMchNo(),
                payParam.getCapability(), null, ProductEnum.LESHUA_PAY.getCode());
        payParam.setChannelAppId(wxApp.wxAppId());
    }

    /// 生成乐刷支付异步通知地址(乐刷→平台)
    ///
    /// 路径约定: `{backendBaseUrl}/unipay/callback/{mchNo}/{channelMchNo}/leshua/pay`
    private String buildNotifyUrl(PayTrade order, String channelMchNo) {
        String base = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (StrUtil.isBlank(base)) {
            throw new BizInfoException(DaxPayErrorCode.CONFIG_ERROR, "error.common.backendBaseUrlNotConfigured");
        }
        return StrUtil.format("{}/unipay/callback/{}/{}/leshua/pay",
                base, order.getMchNo(), channelMchNo);
    }

    /// 是否微信 JSAPI/小程序支付(乐刷 get_tdcode WXZF, 需要 appid 拉起微信收银台;
    /// 判定范围由产品策略 [LeshuaProductStrategy#wxAppRequiredCapabilities] 声明)
    private boolean isWechatJsapiOrMini(String methodCode) {
        PayMethodEnum method = PayMethodEnum.findByCode(methodCode);
        return ProductStrategySupport.capabilitiesForMethod(productStrategy, method).stream()
                .anyMatch(productStrategy.wxAppRequiredCapabilities()::contains);
    }

    /// 平台支付方式([PayMethodEnum] code) → 乐刷三要素
    private static MethodMapping mapMethod(String methodCode) {
        PayMethodEnum m = PayMethodEnum.findByCode(methodCode);
        return switch (m) {
            // 条码支付(微信/支付宝/银联付款码, 走 upload_authcode, 乐刷据 authCode 自动识别底层渠道)
            case WECHAT_BARCODE, ALIPAY_BARCODE, UNION_BARCODE ->
                    new MethodMapping(LeshuaPayMethod.UPLOAD_AUTHCODE, null, null, null);
            // 微信预下单(JSAPI 公众号 / MINI 小程序)
            case WECHAT_JSAPI -> new MethodMapping(LeshuaPayMethod.GET_TDCODE, "WXZF", "1", LeshuaPayBodyType.JSAPI);
            case WECHAT_MINI -> new MethodMapping(LeshuaPayMethod.GET_TDCODE, "WXZF", "3", LeshuaPayBodyType.JSAPI);
            // 支付宝预下单(扫码 / JSAPI / 小程序)
            case ALIPAY_QR -> new MethodMapping(LeshuaPayMethod.GET_TDCODE, "ZFBZF", "0", LeshuaPayBodyType.QR_CODE);
            case ALIPAY_JSAPI -> new MethodMapping(LeshuaPayMethod.GET_TDCODE, "ZFBZF", "1", LeshuaPayBodyType.IDENTIFIER);
            // 云闪付预下单(扫码 / JSAPI)
            case UNION_QR -> new MethodMapping(LeshuaPayMethod.GET_TDCODE, "UPSMZF", "0", LeshuaPayBodyType.QR_CODE);
            case UNION_JSAPI -> new MethodMapping(LeshuaPayMethod.GET_TDCODE, "UPSMZF", "1", LeshuaPayBodyType.LINK);
            default -> throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.channel.leshua.unsupportedPayMethod", methodCode);
        };
    }

    /// 解析子应用响应为支付结果 BO
    private PayTradeResultBo toPayResult(LeshuaPayResp resp) {
        PayTradeResultBo bo = new PayTradeResultBo()
                .setOutOrderNo(resp.getLeshuaOrderId())
                .setComplete(Boolean.TRUE.equals(resp.getComplete()))
                .setPayBody(resp.getPayBody());

        // 支付内容类型映射(子应用 LeshuaPayBodyType → 平台 PayBodyTypeEnum)
        if (Objects.nonNull(resp.getPayBodyType())) {
            switch (resp.getPayBodyType()) {
                case LINK -> bo.setPayBodyType(PayBodyTypeEnum.LINK);
                case QR_CODE -> bo.setPayBodyType(PayBodyTypeEnum.QR_CODE);
                case JSAPI -> bo.setPayBodyType(PayBodyTypeEnum.JSAPI);
                case IDENTIFIER -> bo.setPayBodyType(PayBodyTypeEnum.IDENTIFIER);
            }
        }

        // 完成时间与金额(付款码同步成功时返回)
        bo.setFinishTime(resp.getFinishTime());
        bo.setTotalAmount(resp.getTotalAmount());
        bo.setRealAmount(resp.getRealAmount());
        bo.setBuyerPayAmount(resp.getRealAmount());
        // 用户标识
        bo.setBuyerId(resp.getBuyerId());
        return bo;
    }

    /// 支付方式映射内部封装
    private record MethodMapping(LeshuaPayMethod method, String payWay, String jspayFlag,
                                  LeshuaPayBodyType bodyType) {
    }
}
