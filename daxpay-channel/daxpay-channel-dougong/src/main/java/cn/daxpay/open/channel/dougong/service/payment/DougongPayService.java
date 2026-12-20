package cn.daxpay.open.channel.dougong.service.payment;

import cn.daxpay.open.channel.dougong.client.DougongChannelClient;
import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;
import cn.daxpay.open.channel.dougong.client.enums.DougongPayMethod;
import cn.daxpay.open.channel.dougong.client.req.DougongPayReq;
import cn.daxpay.open.channel.dougong.client.resp.DougongPayResp;
import cn.daxpay.open.payment.common.result.DaxResult;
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

/// # 斗拱服务商支付执行业务服务
///
/// 通过 [DougongChannelClient] 调用子应用 dax-pay-channel-two 完成斗拱(汇付天下)支付下单。
/// 请求构建、响应解析全部在本类中完成。
///
/// 斗拱聚合通道: 一个接口承载微信/支付宝/银联三种底层渠道, 由 tradeType(隐含在 [DougongPayMethod])决定路由。
@Slf4j
@Service
@RequiredArgsConstructor
public class DougongPayService {

    private final DougongChannelClient dougongChannelClient;
    private final PlatformUrlConfigService platformUrlConfigService;

    /// 执行斗拱支付
    public PayTradeResultBo pay(PayTrade order, NormalPayParam payParam, DougongSdkCredential credential) {
        // 平台支付方式 → 斗拱支付方式(含 tradeType + bodyType)
        DougongPayMethod method = mapMethod(payParam.getMethod());

        // 构建请求
        DougongPayReq req = new DougongPayReq();
        // 使用支付交易号作为商户订单号透传给汇付(reqSeqId), 回调时凭此反查 PayTrade
        req.setOutTradeNo(order.getTradeNo());
        req.setReqDate(DougongRequestDate.format(order.getCreateTime()));
        req.setAmount(payParam.getAmount());
        req.setTitle(payParam.getTitle());
        req.setDescription(payParam.getDescription());
        req.setMethod(method);
        // JSAPI/MINI 场景的用户标识(微信 openid / 支付宝 buyerId)
        req.setOpenId(payParam.getOpenId());
        // 通道应用 AppId(微信 sub_appid 等)
        req.setChannelAppId(payParam.getChannelAppId());
        req.setClientIp(payParam.getClientIp());
        req.setNotifyUrl(this.buildNotifyUrl(order, payParam.getChannelMchNo()));
        req.setExpireTime(payParam.getExpiredTime());
        req.setCredential(credential);

        // 调用子应用
        DaxResult<DougongPayResp> result = dougongChannelClient.pay(req);
        // 子应用返回"结果未知"(上游通道连接中断/读超时): 保持 PROCESSING 交由定时同步查单纠正,
        // 避免误判 FAIL 导致资金悬挂
        if (result.getCode() == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown",
                    new RuntimeException(result.getMsg()));
        }
        if (result.getCode() != 0) {
            // 子应用返回失败时打出原始错误(汇付侧真实原因), 异常参数只透传给前端不进 ERROR 日志
            log.error("斗拱支付子应用调用失败: tradeNo={}, code={}, msg={}",
                    order.getTradeNo(), result.getCode(), result.getMsg());
            throw new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.dougong.payFailed", result.getMsg());
        }

        return toPayResult(result.getData());
    }

    /// 生成斗拱支付异步通知地址(汇付→平台)
    ///
    /// 路径约定: `{backendBaseUrl}/unipay/callback/{mchNo}/{channelMchNo}/dougong/pay`
    private String buildNotifyUrl(PayTrade order, String channelMchNo) {
        String base = platformUrlConfigService.getUrlConfig().getBackendBaseUrl();
        if (StrUtil.isBlank(base)) {
            throw new BizInfoException(DaxPayErrorCode.CONFIG_ERROR, "error.common.backendBaseUrlNotConfigured");
        }
        return StrUtil.format("{}/unipay/callback/{}/{}/dougong/pay",
                base, order.getMchNo(), channelMchNo);
    }

    /// 平台支付方式([PayMethodEnum] code) → 斗拱支付方式
    private static DougongPayMethod mapMethod(String methodCode) {
        PayMethodEnum m = PayMethodEnum.findByCode(methodCode);
        return switch (m) {
            // 微信(扫码/JSAPI/小程序)
            case WECHAT_QR -> DougongPayMethod.WECHAT_QR;
            case WECHAT_JSAPI -> DougongPayMethod.WECHAT_JSAPI;
            case WECHAT_MINI -> DougongPayMethod.WECHAT_MINI;
            // 支付宝(扫码/JSAPI/小程序)
            case ALIPAY_QR -> DougongPayMethod.ALIPAY_QR;
            case ALIPAY_JSAPI -> DougongPayMethod.ALIPAY_JSAPI;
            // 银联(扫码)
            case UNION_QR -> DougongPayMethod.UNION_QR;
            // 数字人民币(扫码, 付款方限数币APP钱包)
            case ECNY_QR -> DougongPayMethod.ECNY_QR;
            default -> throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.channel.dougong.unsupportedPayMethod", methodCode);
        };
    }

    /// 解析子应用响应为支付结果 BO
    private PayTradeResultBo toPayResult(DougongPayResp resp) {
        PayTradeResultBo bo = new PayTradeResultBo()
                .setOutOrderNo(resp.getTradeNo())
                // 斗拱下单均为异步受理, 最终状态由回调/同步确认
                .setComplete(Boolean.TRUE.equals(resp.getComplete()))
                .setPayBody(resp.getPayBody());
        // 支付内容类型映射(子应用 DougongPayBodyType → 平台 PayBodyTypeEnum)
        if (Objects.nonNull(resp.getPayBodyType())) {
            switch (resp.getPayBodyType()) {
                case QR_CODE -> bo.setPayBodyType(PayBodyTypeEnum.QR_CODE);
                case JSAPI -> bo.setPayBodyType(PayBodyTypeEnum.JSAPI);
                case IDENTIFIER -> bo.setPayBodyType(PayBodyTypeEnum.IDENTIFIER);
            }
        }
        return bo;
    }
}
