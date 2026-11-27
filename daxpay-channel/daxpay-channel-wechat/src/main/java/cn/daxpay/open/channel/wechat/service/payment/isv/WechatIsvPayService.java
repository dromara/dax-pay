package cn.daxpay.open.channel.wechat.service.payment.isv;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.enums.WechatPayBodyType;
import cn.daxpay.open.channel.wechat.client.enums.WechatPayMethod;
import cn.daxpay.open.channel.wechat.client.req.WechatPayReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatPayResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.common.util.PayAttachSupport;
import cn.daxpay.open.payment.common.util.PayResultLandingUrl;
import cn.daxpay.open.payment.trade.runtime.bo.PayTradeResultBo;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.unipay.param.trade.pay.NormalPayParam;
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
import java.util.Objects;

/// # 微信服务商支付执行业务服务
///
/// 通过 [WechatChannelClient] 调用子应用 dax-pay-channel-one 完成微信服务商支付下单。
/// 与直连模式([cn.daxpay.open.channel.wechat.service.payment.pay.WechatPayService])的核心差异:
/// - 调用服务商端点 `/channel/wechat/isv/pay`(子应用内部走 `/v3/partner/transactions/*`)
/// - 异步通知回调路径用 `/wechat/isv/pay`(服务商用服务商 apiV3Key 解密)
///
/// 请求构建、响应解析与直连模式一致(子应用返回结构相同)。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatIsvPayService {

    private final WechatChannelClient wechatChannelClient;
    private final PlatformUrlConfigService platformUrlConfigService;

    /// 微信 h5_info.app_url(wap_url) 最长128字符
    private static final int WECHAT_WAP_URL_MAX = 128;
    /// 微信 h5_info.app_name(wap_name) 最长64字符
    private static final int WECHAT_WAP_NAME_MAX = 64;

    /// 执行微信服务商支付
    ///
    /// @param order      支付订单(tradeNo 作为 out_trade_no)
    /// @param payParam   支付参数
    /// @param credential 通道调用凭证(服务商模式, 含 sp_mchid/sub_mchid/sp_appid/sub_appid)
    /// @return 支付结果
    public PayTradeResultBo pay(PayTrade order, NormalPayParam payParam, WechatSdkCredential credential) {
        // 构建请求(与直连一致)
        WechatPayReq req = new WechatPayReq();
        // 使用支付交易号作为商户订单号透传给微信, 回调时凭此反查 PayTrade
        req.setOutTradeNo(order.getTradeNo());
        req.setAmount(payParam.getAmount());
        req.setDescription(payParam.getTitle());
        // 商品明细: 透传子应用映射微信 detail.goods_detail(与直连同构), 空则不传
        req.setGoodsDetail(payParam.getGoodsDetail());
        req.setMethod(mapMethod(payParam.getMethod()));
        req.setAuthCode(payParam.getAuthCode());
        req.setOpenId(payParam.getOpenId());
        req.setAttach(payParam.getAttach());
        // attach 回调需原样返回不可截断, 平台允许500但微信限128, 超长直接报错
        // 纵深防御: 建单前已由策略 doBeforePay 按同一口径拦截, 此处兜底非下单链路(如直接调用本服务)
        PayAttachSupport.validateWechatAttach(payParam.getAttach());
        req.setNotifyUrl(this.buildNotifyUrl(order, payParam.getChannelMchNo()));
        // 关单时间: payHandle 已将容器过期时间回填到 payParam(新建单兜底默认30分钟/幂等重入沿用已有单)
        req.setExpireTime(payParam.getExpiredTime());
        if (req.getMethod() == WechatPayMethod.H5) {
            // 用户终端IP(H5必填): 上游入口(NormalPayService/CashierPayService 等)已对 clientIp 做兜底提取
            req.setPayerClientIp(payParam.getClientIp());
            // wap_url(H5必填): 恒为平台支付结果页, 支付完成后先落平台结果卡, 再由结果页带回商户
            req.setWapUrl(this.buildWapUrl(order.getTradeNo()));
            // wap_name(纯展示字段): 平台标题最长100, 微信限64, 超长安全截断
            req.setWapName(StrUtil.subPre(payParam.getTitle(), WECHAT_WAP_NAME_MAX));
        }
        // 分账订单标识: 透传微信 profit_sharing=true
        req.setAllocation(Boolean.TRUE.equals(payParam.getAllocation()));
        req.setCredential(credential);

        // 调用子应用服务商端点
        DaxResult<WechatPayResp> result = wechatChannelClient.isvPay(req);
        // 子应用返回"结果未知"(用户支付中/付款码已使用/订单已支付): 保持 PROCESSING 交由同步纠正,
        // 避免误判 FAIL 导致"资金已动但订单失败"悬挂
        if (result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.wechat.payFailed", result.getMsg());
        }

        return toPayResult(result.getData());
    }

    /// 生成微信服务商支付异步通知地址(微信→平台)
    ///
    /// 服务商回调路径: `{backendBaseUrl}/unipay/callback/{mchNo}/{channelMchNo}/wechat/isv/pay`
    /// (与直连 `/wechat/pay` 分离, 服务商回调用服务商 apiV3Key 解密)
    private String buildNotifyUrl(PayTrade order, String channelMchNo) {
        String base = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (StrUtil.isBlank(base)) {
            // backendBaseUrl 未配置时抛清晰异常
            throw new BizInfoException(DaxPayErrorCode.CONFIG_ERROR, "error.common.backendBaseUrlNotConfigured");
        }
        return StrUtil.format("{}/unipay/callback/{}/{}/wechat/isv/pay",
                base, order.getMchNo(), channelMchNo);
    }

    /// 构建H5场景地址(wap_url): 平台支付结果页
    ///
    /// 恒为 `{paymentGatewayBaseUrl}/pay-result/{tradeNo}`, 不再直跳商户 returnUrl:
    /// 商户 returnUrl 改由结果页查单后以平台私钥签名的 redirectUrl 形式下发,
    /// 与支付宝 PC/WAP 口径一致, 保证同步回跳参数可验签。
    /// 该域名需在微信商户平台H5支付场景中登记; 微信限128字符, 超长报错不截断(与直连模式一致)
    private String buildWapUrl(String tradeNo) {
        String wapUrl = PayResultLandingUrl.build(this.getPaymentGatewayBaseUrl(), tradeNo);
        if (StrUtil.length(wapUrl) > WECHAT_WAP_URL_MAX) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.wechat.h5WapUrlTooLong", StrUtil.length(wapUrl));
        }
        return wapUrl;
    }

    /// 平台支付网关地址(生成 wap_url 用), 未配置时抛清晰异常
    private String getPaymentGatewayBaseUrl() {
        String base = platformUrlConfigService.getUrlConfig().getPaymentGatewayBaseUrl();
        if (StrUtil.isBlank(base)) {
            // paymentGatewayBaseUrl 未配置时抛清晰异常, 与 buildNotifyUrl 对 backendBaseUrl 的处理对齐
            throw new BizInfoException(DaxPayErrorCode.CONFIG_ERROR, "error.common.h5SceneUrlNotConfigured");
        }
        return base;
    }

    /// 平台支付方式([PayMethodEnum] code) -> 微信通道支付方式
    private static WechatPayMethod mapMethod(String methodCode) {
        PayMethodEnum m = PayMethodEnum.findByCode(methodCode);
        return switch (m) {
            case WECHAT_QR -> WechatPayMethod.NATIVE;
            case WECHAT_JSAPI -> WechatPayMethod.JSAPI;
            case WECHAT_MINI -> WechatPayMethod.MINI;
            case WECHAT_APP -> WechatPayMethod.APP;
            case WECHAT_H5 -> WechatPayMethod.H5;
            case WECHAT_BARCODE -> WechatPayMethod.MICROPAY;
            default -> throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.channel.wechat.unsupportedPayMethod", methodCode);
        };
    }

    /// 解析子应用响应为支付结果 BO
    private PayTradeResultBo toPayResult(WechatPayResp resp) {
        PayTradeResultBo bo = new PayTradeResultBo()
                .setOutOrderNo(resp.getTransactionId())
                .setComplete(Boolean.TRUE.equals(resp.getComplete()))
                .setPayBody(resp.getPayBody());

        // 支付内容类型映射(子应用 WechatPayBodyType -> 平台 PayBodyTypeEnum)
        WechatPayBodyType bodyType = resp.getPayBodyType();
        if (Objects.nonNull(bodyType)) {
            switch (bodyType) {
                case LINK -> bo.setPayBodyType(PayBodyTypeEnum.LINK);
                case QR_CODE -> bo.setPayBodyType(PayBodyTypeEnum.QR_CODE);
                case JSAPI -> bo.setPayBodyType(PayBodyTypeEnum.JSAPI);
                case APP_ORDER_STR, IDENTIFIER -> bo.setPayBodyType(PayBodyTypeEnum.IDENTIFIER);
            }
        }

        // 完成时间(MICROPAY 同步成功时返回)
        bo.setFinishTime(resp.getFinishTime());
        // 金额(MICROPAY 同步成功时返回)
        bo.setTotalAmount(resp.getTotalAmount());
        bo.setRealAmount(resp.getPayerTotal());
        bo.setBuyerPayAmount(resp.getPayerTotal());
        // 用户标识
        bo.setBuyerId(resp.getOpenId());
        return bo;
    }
}
