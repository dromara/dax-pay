package cn.daxpay.open.channel.wechat.client;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatCallbackParseReq;
import cn.daxpay.open.channel.wechat.client.req.WechatCloseReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintDetailReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintDownloadImageReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintFinishReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintListReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintNotifyUrlQueryReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintNotifyUrlReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintReplyReq;
import cn.daxpay.open.channel.wechat.client.req.WechatComplaintUploadImageReq;
import cn.daxpay.open.channel.wechat.client.req.WechatPayReq;
import cn.daxpay.open.channel.wechat.client.req.WechatRefundReq;
import cn.daxpay.open.channel.wechat.client.req.WechatRefundSyncReq;
import cn.daxpay.open.channel.wechat.client.req.WechatSyncReq;
import cn.daxpay.open.channel.wechat.client.req.WechatTransferReq;
import cn.daxpay.open.channel.wechat.client.req.WechatAllocReq;
import cn.daxpay.open.channel.wechat.client.req.WechatAllocReceiverReq;
import cn.daxpay.open.channel.wechat.client.resp.WechatCallbackParseResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintCallbackParseResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatTransferCallbackParseResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatCloseResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintImageResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintItemResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintListResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatComplaintNotifyUrlResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatPayResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatRefundResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatRefundSyncResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatSyncResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatTransferResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatAllocResp;
import cn.daxpay.open.channel.wechat.client.resp.WechatAllocReceiverResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/// # 微信通道客户端
///
/// 声明式 HTTP 接口, 调用子应用 dax-pay-channel-one 的微信**支付**通道接口。
/// 公众号/小程序 OAuth 认证见 capability-wechat, 不经本客户端。
@HttpExchange(accept = MediaType.APPLICATION_JSON_VALUE, contentType = MediaType.APPLICATION_JSON_VALUE)
public interface WechatChannelClient {

    /// 支付下单
    @PostExchange("/channel/wechat/pay")
    DaxResult<WechatPayResp> pay(@RequestBody WechatPayReq req);

    /// 支付同步(查询微信订单状态)
    @PostExchange("/channel/wechat/sync")
    DaxResult<WechatSyncResp> sync(@RequestBody WechatSyncReq req);

    /// 关闭微信订单
    @PostExchange("/channel/wechat/close")
    DaxResult<WechatCloseResp> close(@RequestBody WechatCloseReq req);

    /// 退款
    @PostExchange("/channel/wechat/refund")
    DaxResult<WechatRefundResp> refund(@RequestBody WechatRefundReq req);

    /// 退款同步(查询退款状态)
    @PostExchange("/channel/wechat/refund-sync")
    DaxResult<WechatRefundSyncResp> refundSync(@RequestBody WechatRefundSyncReq req);

    /// 转账(商家转账到零钱 V3)
    @PostExchange("/channel/wechat/transfer")
    DaxResult<WechatTransferResp> transfer(@RequestBody WechatTransferReq req);

    /// 转账同步(查询转账状态)
    @PostExchange("/channel/wechat/transfer-sync")
    DaxResult<WechatTransferResp> transferSync(@RequestBody WechatTransferReq req);

    /// 发起分账(微信 V3 profitsharing/orders)
    @PostExchange("/channel/wechat/alloc")
    DaxResult<WechatAllocResp> alloc(@RequestBody WechatAllocReq req);

    /// 分账完结(解冻剩余冻结资金, V3 profitsharing/orders/unfreeze)
    @PostExchange("/channel/wechat/alloc-finish")
    DaxResult<WechatAllocResp> allocFinish(@RequestBody WechatAllocReq req);

    /// 分账同步(查询分账状态)
    @PostExchange("/channel/wechat/alloc-sync")
    DaxResult<WechatAllocResp> allocSync(@RequestBody WechatAllocReq req);

    /// 绑定分账接收方(V3 profitsharing/receivers/add)
    @PostExchange("/channel/wechat/alloc-receiver/bind")
    DaxResult<WechatAllocReceiverResp> allocReceiverBind(@RequestBody WechatAllocReceiverReq req);

    /// 解绑分账接收方(V3 profitsharing/receivers/delete)
    @PostExchange("/channel/wechat/alloc-receiver/unbind")
    DaxResult<WechatAllocReceiverResp> allocReceiverUnbind(@RequestBody WechatAllocReceiverReq req);

    // ===== 服务商模式(isv), 对应子应用 /channel/wechat/isv/* 端点 =====

    /// 服务商支付下单
    @PostExchange("/channel/wechat/isv/pay")
    DaxResult<WechatPayResp> isvPay(@RequestBody WechatPayReq req);

    /// 服务商支付同步(查询微信订单状态)
    @PostExchange("/channel/wechat/isv/sync")
    DaxResult<WechatSyncResp> isvSync(@RequestBody WechatSyncReq req);

    /// 服务商关闭微信订单
    @PostExchange("/channel/wechat/isv/close")
    DaxResult<WechatCloseResp> isvClose(@RequestBody WechatCloseReq req);

    /// 服务商退款
    @PostExchange("/channel/wechat/isv/refund")
    DaxResult<WechatRefundResp> isvRefund(@RequestBody WechatRefundReq req);

    /// 服务商退款同步(查询退款状态)
    @PostExchange("/channel/wechat/isv/refund-sync")
    DaxResult<WechatRefundSyncResp> isvRefundSync(@RequestBody WechatRefundSyncReq req);

    /// 服务商绑定分账接收方(V3 profitsharing/receivers/add, sub_mchid 维度)
    @PostExchange("/channel/wechat/isv/alloc-receiver/bind")
    DaxResult<WechatAllocReceiverResp> isvAllocReceiverBind(@RequestBody WechatAllocReceiverReq req);

    /// 服务商解绑分账接收方(V3 profitsharing/receivers/delete, sub_mchid 维度)
    @PostExchange("/channel/wechat/isv/alloc-receiver/unbind")
    DaxResult<WechatAllocReceiverResp> isvAllocReceiverUnbind(@RequestBody WechatAllocReceiverReq req);

    /// 支付回调验签解析(转发到子应用验签)
    @PostExchange("/channel/wechat/callback/parse-pay")
    DaxResult<WechatCallbackParseResp> parsePayCallback(@RequestBody WechatCallbackParseReq req);

    /// 退款回调验签解析(转发到子应用验签)
    @PostExchange("/channel/wechat/callback/parse-refund")
    DaxResult<WechatCallbackParseResp> parseRefundCallback(@RequestBody WechatCallbackParseReq req);

    /// 转账回调验签解析(转发到子应用验签)
    @PostExchange("/channel/wechat/callback/parse-transfer")
    DaxResult<WechatTransferCallbackParseResp> parseTransferCallback(@RequestBody WechatCallbackParseReq req);

    /// 投诉回调验签解析(转发到子应用验签)
    @PostExchange("/channel/wechat/callback/parse-complaint")
    DaxResult<WechatComplaintCallbackParseResp> parseComplaintCallback(@RequestBody WechatCallbackParseReq req);

    // ===== 消费者投诉(商户投诉 v2), 对应子应用 /channel/wechat/complaint/* 端点 =====

    /// 投诉列表查询(时间窗内分页聚合, 含协商历史)
    @PostExchange("/channel/wechat/complaint/list")
    DaxResult<WechatComplaintListResp> complaintList(@RequestBody WechatComplaintListReq req);

    /// 投诉单详情查询(按通道投诉单号回查单笔, 含协商历史)
    @PostExchange("/channel/wechat/complaint/detail")
    DaxResult<WechatComplaintItemResp> complaintDetail(@RequestBody WechatComplaintDetailReq req);

    /// 投诉留言回复(V3 complaint response)
    @PostExchange("/channel/wechat/complaint/reply")
    DaxResult<Void> complaintReply(@RequestBody WechatComplaintReplyReq req);

    /// 投诉反馈处理完成(V3 complaint complete)
    @PostExchange("/channel/wechat/complaint/finish")
    DaxResult<Void> complaintFinish(@RequestBody WechatComplaintFinishReq req);

    /// 投诉凭证图片上传(images/upload)
    @PostExchange("/channel/wechat/complaint/upload-image")
    DaxResult<WechatComplaintImageResp> complaintUploadImage(@RequestBody WechatComplaintUploadImageReq req);

    /// 用户投诉图片代理下载(临时 mediaUrl)
    @PostExchange("/channel/wechat/complaint/download-image")
    DaxResult<WechatComplaintImageResp> complaintDownloadImage(@RequestBody WechatComplaintDownloadImageReq req);

    /// 投诉通知地址注册(微信 V3 complaints-v2 notify-url)
    @PostExchange("/channel/wechat/complaint/notify-url/add")
    DaxResult<WechatComplaintNotifyUrlResp> complaintNotifyUrlAdd(@RequestBody WechatComplaintNotifyUrlReq req);

    /// 投诉通知地址查询
    @PostExchange("/channel/wechat/complaint/notify-url/get")
    DaxResult<WechatComplaintNotifyUrlResp> complaintNotifyUrlGet(@RequestBody WechatComplaintNotifyUrlQueryReq req);

    /// 投诉通知地址删除
    @PostExchange("/channel/wechat/complaint/notify-url/delete")
    DaxResult<Void> complaintNotifyUrlDelete(@RequestBody WechatComplaintNotifyUrlQueryReq req);

    /// 查询特约商户最大分账比例，单位为万分之一
    @PostExchange("/channel/wechat/isv/query-max-ratio")
    DaxResult<Integer> queryMaxRatio(@RequestBody WechatSdkCredential credential);
}
