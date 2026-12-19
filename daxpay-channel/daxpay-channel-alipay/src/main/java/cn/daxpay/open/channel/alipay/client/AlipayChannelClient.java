package cn.daxpay.open.channel.alipay.client;

import cn.daxpay.open.channel.alipay.client.req.AlipayAppAuthTokenReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayCallbackParseReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayCloseReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintDetailReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintFinishReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintListReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintReplyReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayComplaintUploadImageReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayPayReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayRefundReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayRefundSyncReq;
import cn.daxpay.open.channel.alipay.client.req.AlipaySyncReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayTransferReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayAllocReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayAllocReceiverReq;
import cn.daxpay.open.channel.alipay.client.req.AlipayAllocReceiverQueryReq;
import cn.daxpay.open.channel.alipay.client.resp.AlipayAppAuthTokenResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayCallbackParseResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayTransferCallbackParseResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayCloseResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayComplaintItemResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayComplaintListResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayComplaintUploadImageResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayPayResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayRefundResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayRefundSyncResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipaySyncResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayTransferResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayAllocResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayAllocReceiverResp;
import cn.daxpay.open.channel.alipay.client.resp.AlipayAllocReceiverQueryResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

/// # 支付宝通道客户端
///
/// 声明式 HTTP 接口, 调用子应用 dax-pay-channel-one 的支付宝通道接口。
@HttpExchange(accept = MediaType.APPLICATION_JSON_VALUE, contentType = MediaType.APPLICATION_JSON_VALUE)
public interface AlipayChannelClient {

    /// 支付下单
    @PostExchange("/channel/alipay/pay")
    DaxResult<AlipayPayResp> pay(@RequestBody AlipayPayReq req);

    /// 支付同步(查询支付宝订单状态)
    @PostExchange("/channel/alipay/sync")
    DaxResult<AlipaySyncResp> sync(@RequestBody AlipaySyncReq req);

    /// 关闭/撤销支付宝订单
    @PostExchange("/channel/alipay/close")
    DaxResult<AlipayCloseResp> close(@RequestBody AlipayCloseReq req);

    /// 退款
    @PostExchange("/channel/alipay/refund")
    DaxResult<AlipayRefundResp> refund(@RequestBody AlipayRefundReq req);

    /// 退款同步(查询退款状态)
    @PostExchange("/channel/alipay/refund-sync")
    DaxResult<AlipayRefundSyncResp> refundSync(@RequestBody AlipayRefundSyncReq req);

    /// 转账(单笔转账 alipay.fund.trans.uni.transfer)
    @PostExchange("/channel/alipay/transfer")
    DaxResult<AlipayTransferResp> transfer(@RequestBody AlipayTransferReq req);

    /// 转账同步(查询转账状态)
    @PostExchange("/channel/alipay/transfer-sync")
    DaxResult<AlipayTransferResp> transferSync(@RequestBody AlipayTransferReq req);

    /// 发起分账(alipay.trade.order.settle)
    @PostExchange("/channel/alipay/alloc")
    DaxResult<AlipayAllocResp> alloc(@RequestBody AlipayAllocReq req);

    /// 分账同步(alipay.trade.order.settle.query)
    @PostExchange("/channel/alipay/alloc-sync")
    DaxResult<AlipayAllocResp> allocSync(@RequestBody AlipayAllocReq req);

    /// 查询支付宝直连应用下的全部分账关系
    @PostExchange("/channel/alipay/alloc-receiver/query")
    DaxResult<List<AlipayAllocReceiverQueryResp>> allocReceiverQuery(@RequestBody AlipayAllocReceiverQueryReq req);

    /// 绑定分账接收方(alipay.trade.royalty.relation.bind, 直连/服务商共用端点)
    @PostExchange("/channel/alipay/alloc-receiver/bind")
    DaxResult<AlipayAllocReceiverResp> allocReceiverBind(@RequestBody AlipayAllocReceiverReq req);

    /// 解绑分账接收方(alipay.trade.royalty.relation.unbind, 直连/服务商共用端点)
    @PostExchange("/channel/alipay/alloc-receiver/unbind")
    DaxResult<AlipayAllocReceiverResp> allocReceiverUnbind(@RequestBody AlipayAllocReceiverReq req);

    /// 支付回调验签解析(转发子应用)
    @PostExchange("/channel/alipay/callback/parse-pay")
    DaxResult<AlipayCallbackParseResp> parsePayCallback(@RequestBody AlipayCallbackParseReq req);

    /// 退款回调验签解析(转发子应用)
    @PostExchange("/channel/alipay/callback/parse-refund")
    DaxResult<AlipayCallbackParseResp> parseRefundCallback(@RequestBody AlipayCallbackParseReq req);

    /// 转账回调验签解析(转发子应用)
    @PostExchange("/channel/alipay/callback/parse-transfer")
    DaxResult<AlipayTransferCallbackParseResp> parseTransferCallback(@RequestBody AlipayCallbackParseReq req);

    /// 应用授权码换取 app_auth_token(代运营授权)
    @PostExchange("/channel/alipay/auth/app-token")
    DaxResult<AlipayAppAuthTokenResp> exchangeAppAuthToken(@RequestBody AlipayAppAuthTokenReq req);

    // ===== 消费者投诉, 对应子应用 /channel/alipay/complaint/* 端点 =====

    /// 投诉列表查询(alipay.security.risk.complaint.info.batchquery, 时间窗内分页聚合)
    @PostExchange("/channel/alipay/complaint/list")
    DaxResult<AlipayComplaintListResp> complaintList(@RequestBody AlipayComplaintListReq req);

    /// 投诉单笔查询(alipay.security.risk.complaint.info.query, 按投诉工单ID回查)
    @PostExchange("/channel/alipay/complaint/detail")
    DaxResult<AlipayComplaintItemResp> complaintDetail(@RequestBody AlipayComplaintDetailReq req);

    /// 投诉留言回复(alipay.security.risk.complaint.reply.send)
    @PostExchange("/channel/alipay/complaint/reply")
    DaxResult<Void> complaintReply(@RequestBody AlipayComplaintReplyReq req);

    /// 投诉处理完结(alipay.security.risk.complaint.process.finish)
    @PostExchange("/channel/alipay/complaint/finish")
    DaxResult<Void> complaintFinish(@RequestBody AlipayComplaintFinishReq req);

    /// 投诉凭证图片上传(alipay.security.risk.complaint.file.upload)
    @PostExchange("/channel/alipay/complaint/upload-image")
    DaxResult<AlipayComplaintUploadImageResp> complaintUploadImage(@RequestBody AlipayComplaintUploadImageReq req);
}
