package cn.daxpay.open.channel.ums.service.payment.sync;

import cn.daxpay.open.channel.ums.client.UmsChannelClient;
import cn.daxpay.open.channel.ums.client.credential.UmsSdkCredential;
import cn.daxpay.open.channel.ums.client.enums.UmsPayMethod;
import cn.daxpay.open.channel.ums.client.req.UmsSyncReq;
import cn.daxpay.open.channel.ums.client.resp.UmsSyncResp;
import cn.daxpay.open.channel.ums.code.UmsCode;
import cn.daxpay.open.channel.ums.util.UmsDateUtil;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.PaySyncResultBo;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 银联商务支付同步业务服务
///
/// 通过 [UmsChannelClient] 调用子应用查询银联商务订单状态,
/// 将统一状态码(SUCCESS/PROGRESS/CLOSED)映射为平台 [PayFundStatusEnum]。
@Slf4j
@Service
@RequiredArgsConstructor
public class UmsSyncService {

    private final UmsChannelClient umsChannelClient;

    /// 执行银联商务支付同步
    public PaySyncResultBo sync(PayTrade trade, UmsSdkCredential credential, UmsPayMethod method) {
        UmsSyncReq req = new UmsSyncReq();
        req.setOutTradeNo(trade.getTradeNo());
        // 原订单创建时间(UTC), 子应用按通道时区转换为银联商务 billDate(yyyy-MM-dd)
        req.setBillDate(trade.getCreateTime());
        // 支付方式由产品策略决定(扫码类走 bills 查询, H5 类走 netpay 查询)
        req.setMethod(method);
        req.setCredential(credential);

        DaxResult<UmsSyncResp> result = umsChannelClient.sync(req);
        if (result.getCode() != 0) {
            log.error("银联商务通道同步失败: outTradeNo={}, msg={}", trade.getTradeNo(), result.getMsg());
            return new PaySyncResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }

        return toSyncResult(trade, result.getData());
    }

    /// 解析子应用响应
    private PaySyncResultBo toSyncResult(PayTrade trade, UmsSyncResp resp) {
        PaySyncResultBo bo = new PaySyncResultBo();
        bo.setOutOrderNo(resp.getTargetOrderId());
        // 金额
        bo.setRealAmount(resp.getTotalAmount());
        bo.setAmount(resp.getTotalAmount());
        // 买家标识
        bo.setBuyerId(resp.getBuyerId());
        // 支付成功时间(银联商务返回东八区本地时间, 由 UmsDateUtil 解析为带偏移的 OffsetDateTime)
        bo.setFinishTime(UmsDateUtil.parseCst(resp.getPayTime()));

        String tradeStatus = resp.getTradeStatus();
        if (StrUtil.isBlank(tradeStatus)) {
            return bo.setSyncSuccess(false)
                    .setSyncErrorMsg(StrUtil.blankToDefault(resp.getErrorMsg(), "银联商务同步查询失败"));
        }

        // 聚合扫码(一码多付): 成功单的查单响应带回支付厂商(targetSys), 用于回填实际付款钱包
        if (UmsCode.TRADE_STATUS_SUCCESS.equals(tradeStatus) && shouldBackfillProvider(trade)) {
            bo.setProvider(mapActualProvider(resp.getTargetSys()));
        }

        // 统一状态码映射
        return switch (tradeStatus) {
            case UmsCode.TRADE_STATUS_SUCCESS -> bo.setPayStatus(PayFundStatusEnum.SUCCESS);
            case UmsCode.TRADE_STATUS_PROGRESS -> bo.setPayStatus(PayFundStatusEnum.PROCESSING);
            case UmsCode.TRADE_STATUS_CLOSED -> bo.setPayStatus(PayFundStatusEnum.CLOSE);
            default -> bo.setSyncSuccess(false).setSyncErrorMsg("银联商务未知交易状态: " + tradeStatus);
        };
    }

    /// 是否允许按查单结果回填实际钱包
    ///
    /// 与核心层回调口径一致: 仅当前 provider 为空或为聚合渠道(下单渠道与实付钱包分离)时回填,
    /// 分钱包订单(下单即知钱包)不被查单结果覆盖。
    private static boolean shouldBackfillProvider(PayTrade trade) {
        String current = trade.getProvider();
        return StrUtil.isBlank(current)
                || PayProviderEnum.AGGREGATE_PAY.getCode().equals(current);
    }

    /// 银联商务支付厂商(targetSys) → 平台付款钱包
    ///
    /// 与回调路径同口径: 码值域 Alipay / WXPay / UnionPay / ACP / UAC,
    /// 其中 ACP / UAC 无明确钱包语义证据, 保持 null(不回填, 沿用下单时的 provider), 不做猜测。
    private static PayProviderEnum mapActualProvider(String targetSys) {
        if (StrUtil.isBlank(targetSys)) {
            return null;
        }
        return switch (targetSys.trim().toUpperCase()) {
            case "ALIPAY" -> PayProviderEnum.ALIPAY;
            case "WXPAY" -> PayProviderEnum.WECHAT;
            case "UNIONPAY" -> PayProviderEnum.UNION_PAY;
            default -> null;
        };
    }
}
