package cn.daxpay.open.channel.yeepay.service.payment.sync;

import cn.daxpay.open.channel.yeepay.client.YeepayChannelClient;
import cn.daxpay.open.channel.yeepay.client.credential.YeepaySdkCredential;
import cn.daxpay.open.channel.yeepay.client.req.YeepaySyncReq;
import cn.daxpay.open.channel.yeepay.client.resp.YeepaySyncResp;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.runtime.bo.PaySyncResultBo;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.platform.core.enums.pay.channel.PayProviderEnum;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 易宝支付同步业务服务
///
/// 通过 [YeepayChannelClient] 调用子应用查询易宝订单状态,
/// 将统一状态码(SUCCESS/FAIL/CLOSED/PROGRESS)映射为平台 [PayFundStatusEnum]。
@Slf4j
@Service
@RequiredArgsConstructor
public class YeepaySyncService {

    private final YeepayChannelClient yeepayChannelClient;

    /// 执行易宝支付同步
    public PaySyncResultBo sync(PayTrade trade, YeepaySdkCredential credential) {
        YeepaySyncReq req = new YeepaySyncReq();
        req.setOutTradeNo(trade.getTradeNo());
        req.setCredential(credential);

        DaxResult<YeepaySyncResp> result = yeepayChannelClient.sync(req);
        if (result.getCode() != 0) {
            log.error("易宝通道同步失败: outTradeNo={}, msg={}", trade.getTradeNo(), result.getMsg());
            return new PaySyncResultBo()
                    .setSyncSuccess(false)
                    .setSyncErrorMsg(result.getMsg());
        }

        return toSyncResult(trade, result.getData());
    }

    /// 解析子应用响应
    private PaySyncResultBo toSyncResult(PayTrade trade, YeepaySyncResp resp) {
        PaySyncResultBo bo = new PaySyncResultBo();
        bo.setOutOrderNo(resp.getTradeNo());
        bo.setRealAmount(resp.getRealAmount());
        bo.setAmount(resp.getTotalAmount());
        bo.setBuyerId(resp.getBuyerId());
        bo.setFinishTime(resp.getFinishTime());

        String tradeStatus = resp.getTradeStatus();
        if (StrUtil.isBlank(tradeStatus)) {
            return bo.setSyncSuccess(false)
                    .setSyncErrorMsg(StrUtil.blankToDefault(resp.getSyncData(), "易宝同步查询失败"));
        }

        // 聚合扫码(一码多付): 成功单从查询响应中提取底层渠道(channel), 用于回填实际付款钱包
        if ("SUCCESS".equals(tradeStatus) && shouldBackfillProvider(trade)) {
            bo.setProvider(resolveProvider(resp.getSyncData()));
        }

        // 统一状态码映射
        return switch (tradeStatus) {
            case "SUCCESS" -> bo.setSyncSuccess(true).setPayStatus(PayFundStatusEnum.SUCCESS);
            case "FAIL" -> bo.setSyncSuccess(true).setPayStatus(PayFundStatusEnum.FAIL);
            case "CLOSED" -> bo.setSyncSuccess(true).setPayStatus(PayFundStatusEnum.CLOSE);
            default -> bo.setSyncSuccess(true).setPayStatus(PayFundStatusEnum.PROCESSING);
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

    /// 从查询原始响应(syncData)中提取底层渠道并映射为平台付款钱包
    ///
    /// 子应用订单查询响应未单列 channel 字段, 但把 YOP `OrderQueryResponse.result` 整体序列化
    /// 写入了 syncData, 其中 `channel` 的码值域为 WECHAT / ALIPAY / UNIONPAY / APPLEPAY /
    /// ACCOUNTPAY / MEMBERPAY / NCPAY / NET / DCEP(见 YOP SDK `YopQueryOrderResDTO#channel`)。
    /// 解析失败或码值未识别时返回 null(不回填, 沿用下单时的 provider), 不影响同步主流程。
    private PayProviderEnum resolveProvider(String syncData) {
        if (StrUtil.isBlank(syncData)) {
            return null;
        }
        String channel;
        try {
            channel = JSONUtil.parseObj(syncData).getStr("channel");
        } catch (Exception e) {
            log.warn("易宝同步响应 channel 解析失败, 跳过钱包回填: {}", e.getMessage());
            return null;
        }
        if (StrUtil.isBlank(channel)) {
            return null;
        }
        return switch (channel.trim().toUpperCase()) {
            case "WECHAT" -> PayProviderEnum.WECHAT;
            case "ALIPAY" -> PayProviderEnum.ALIPAY;
            case "UNIONPAY" -> PayProviderEnum.UNION_PAY;
            default -> null;
        };
    }
}
