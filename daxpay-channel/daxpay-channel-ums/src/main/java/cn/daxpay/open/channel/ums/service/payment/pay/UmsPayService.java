package cn.daxpay.open.channel.ums.service.payment.pay;

import cn.daxpay.open.channel.ums.client.UmsChannelClient;
import cn.daxpay.open.channel.ums.client.credential.UmsSdkCredential;
import cn.daxpay.open.channel.ums.client.enums.UmsPayBodyType;
import cn.daxpay.open.channel.ums.client.enums.UmsPayMethod;
import cn.daxpay.open.channel.ums.client.req.UmsPayReq;
import cn.daxpay.open.channel.ums.client.resp.UmsPayResp;
import cn.daxpay.open.channel.ums.util.UmsDateUtil;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
import cn.daxpay.open.payment.wx.facade.WxAppFacade;
import cn.daxpay.open.payment.wx.facade.WxAppView;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.PayMethodEnum;
import cn.daxpay.open.platform.core.enums.unipay.PayBodyTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import cn.daxpay.open.platform.system.service.config.infra.PlatformUrlConfigService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

/// # 银联商务支付执行业务服务
///
/// 通过 [UmsChannelClient] 调用子应用 dax-pay-channel-one 完成银联商务支付下单。
/// 银联商务为聚合支付, 扫码方式(支付宝/微信/银联扫码)统一映射为 [UmsPayMethod#QRCODE]。
@Slf4j
@Service
@RequiredArgsConstructor
public class UmsPayService {

    private final UmsChannelClient umsChannelClient;
    private final PlatformUrlConfigService platformUrlConfigService;
    private final WxAppFacade wxAppFacade;

    /// 执行银联商务支付
    public PayTradeResultBo pay(PayTrade order, NormalPayParam payParam, UmsSdkCredential credential) {
        // 构建请求
        UmsPayReq req = new UmsPayReq();
        req.setOutTradeNo(order.getTradeNo());
        req.setAmount(payParam.getAmount());
        req.setDescription(payParam.getTitle());
        // 平台支付方式映射为银联商务通道支付方式
        req.setMethod(this.mapMethod(payParam.getMethod()));
        req.setClientIp(payParam.getClientIp());
        // 通道通知地址(银联商务→平台)
        if (req.getMethod() == UmsPayMethod.BARCODE) {
            req.setAuthCode(payParam.getAuthCode());
        } else {
            req.setNotifyUrl(this.buildNotifyUrl(order, payParam.getChannelMchNo()));
        }
        req.setCredential(credential);
        // 微信小程序收银台支付需 subAppId; 该 wxAppId 已在 doBeforePay 阶段严格解析并回填 channelAppId
        // (未绑定微信应用在建单前即失败), 此处直接取回填值, 不再重复解析
        if (req.getMethod() == UmsPayMethod.WECHAT_CASHIER || req.getMethod() == UmsPayMethod.WECHAT_APP) {
            req.setWxAppId(payParam.getChannelAppId());
        }

        // 调用子应用
        DaxResult<UmsPayResp> result = umsChannelClient.pay(req);
        // 子应用返回"结果未知"(上游通道连接中断/读超时): 保持 PROCESSING 交由定时同步查单纠正,
        // 避免误判 FAIL 导致资金悬挂
        if (result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.ums.payFailed", result.getMsg());
        }

        return toPayResult(result.getData());
    }

    /// 严格解析微信应用并回填 channelAppId(仅微信 JSAPI/小程序/收银台支付), 供 doBeforePay 在建单前校验绑定
    ///
    /// 银联商务的三种微信支付方式统一映射为 [UmsPayMethod#WECHAT_CASHIER], 均需上送 subAppId;
    /// 解析顺序与 [WxAppFacade#resolve] 一致: 显式 channelAppId → 通道商户能力绑定(仅商户档) → 产品级平台默认应用
    /// (product 传交易真实产品码 ums_jsapi/ums_mini 等, 使产品级默认应用参与解析)。
    /// 两档均未命中时抛绑定指引异常, 保证「未绑定微信应用」在建单前失败(不再等到建单后调通道才报错)。
    /// 解析结果回填 [NormalPayParam#channelAppId], 供 doPay 上送子应用、订单落库与风控 openId 名单匹配。
    ///
    /// @param payParam 支付参数(路由已落定 product/channelMchNo/capability, channelAppId 回填后供子应用上送)
    public void resolveWxAppIfRequired(NormalPayParam payParam) {
        if (!requiresWechatApp(payParam.getMethod())) {
            return;
        }
        if (StrUtil.isNotBlank(payParam.getChannelAppId())) {
            return;
        }
        WxAppView wxApp = wxAppFacade.resolve(
                payParam.getMchNo(), payParam.getChannelMchNo(),
                payParam.getCapability(), null, payParam.getProduct());
        payParam.setChannelAppId(wxApp.wxAppId());
    }

    /// 微信收银台和 APP 支付均需要 subAppId
    private static boolean requiresWechatApp(String methodCode) {
        return switch (PayMethodEnum.findByCode(methodCode)) {
            case WECHAT_JSAPI, WECHAT_MINI, WECHAT_CASHIER, WECHAT_APP -> true;
            default -> false;
        };
    }

    /// 生成银联商务支付异步通知地址(银联商务→平台)
    ///
    /// 路径约定: `{backendBaseUrl}/unipay/callback/{mchNo}/{channelMchNo}/ums/pay`
    private String buildNotifyUrl(PayTrade order, String channelMchNo) {
        String base = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (StrUtil.isBlank(base)) {
            throw new BizInfoException(DaxPayErrorCode.CONFIG_ERROR, "error.common.backendBaseUrlNotConfigured");
        }
        return StrUtil.format("{}/unipay/callback/{}/{}/ums/pay",
                base, order.getMchNo(), channelMchNo);
    }

    /// 平台支付方式([PayMethodEnum] code) -> 银联商务通道支付方式
    ///
    /// 银联商务为聚合支付, 所有扫码方式统一映射为 QRCODE;
    /// H5/JSAPI 按支付渠道(支付宝/微信/银联)分别映射。
    private static UmsPayMethod mapMethod(String methodCode) {
        PayMethodEnum m = PayMethodEnum.findByCode(methodCode);
        return switch (m) {
            // 聚合扫码(支付宝/微信/银联扫码统一走银联商务聚合扫码)
            case AGGREGATE_PAY_QRCODE, ALIPAY_QR, WECHAT_QR, UNION_QR -> UmsPayMethod.QRCODE;
            // 支付宝 H5 / PC / 公众号与小程序(银联商务支付宝公众号/小程序统一走 alipayH5 接口)
            case ALIPAY_H5, ALIPAY_PC, ALIPAY_JSAPI -> UmsPayMethod.ALIPAY_H5;
            // 微信 H5
            case WECHAT_H5 -> UmsPayMethod.WECHAT_H5;
            // 微信小程序 / JSAPI / 收银台
            case WECHAT_JSAPI, WECHAT_MINI, WECHAT_CASHIER -> UmsPayMethod.WECHAT_CASHIER;
            // 银联 H5 / JSAPI(云闪付)
            case UNION_H5, UNION_JSAPI -> UmsPayMethod.UNION_JSAPI;
            case WECHAT_APP -> UmsPayMethod.WECHAT_APP;
            case ALIPAY_APP -> UmsPayMethod.ALIPAY_APP;
            case UNION_BARCODE -> UmsPayMethod.BARCODE;
            default -> throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.channel.ums.notSupportMethod", methodCode);
        };
    }

    /// 解析子应用响应为支付结果 BO
    private PayTradeResultBo toPayResult(UmsPayResp resp) {
        PayTradeResultBo bo = new PayTradeResultBo()
                .setOutOrderNo(resp.getOutOrderNo())
                .setPayBody(resp.getPayBody());
        if ("SUCCESS".equals(resp.getTradeStatus())) {
            var finish = UmsDateUtil.parseCst(resp.getFinishTime());
            bo.setComplete(true).setFinishTime(finish == null ? OffsetDateTime.now(ZoneOffset.UTC) : finish);
        }
        // 支付内容类型映射
        UmsPayBodyType bodyType = resp.getPayBodyType();
        if (Objects.nonNull(bodyType)) {
            switch (bodyType) {
                case QR_CODE -> bo.setPayBodyType(PayBodyTypeEnum.QR_CODE);
                case LINK -> bo.setPayBodyType(PayBodyTypeEnum.LINK);
                case APP_PARAMS -> bo.setPayBodyType(PayBodyTypeEnum.JSON);
            }
        }
        return bo;
    }
}
