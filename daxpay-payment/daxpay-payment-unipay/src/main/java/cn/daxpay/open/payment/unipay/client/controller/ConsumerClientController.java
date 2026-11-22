package cn.daxpay.open.payment.unipay.client.controller;

import cn.daxpay.open.payment.trade.runtime.service.pay.gateway.CashierAuthService;
import cn.daxpay.open.payment.unipay.client.result.ConsumerOrderResult;
import cn.daxpay.open.payment.unipay.client.result.ConsumerSummaryResult;
import cn.daxpay.open.payment.unipay.client.service.ConsumerOrderService;
import cn.daxpay.open.payment.unipay.client.service.ConsumerSessionStore;
import cn.daxpay.open.payment.unipay.param.gateway.CashierAuthParam;
import cn.daxpay.open.payment.unipay.result.assist.AuthResult;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/// # 消费端身份与订单(公开)
///
/// 身份口径: 认证接口 `POST /client/consumer/auth` 用 authCode 换取 openId
/// (复用收银台小程序认证能力), 认证成功后服务端下发消费端会话令牌([AuthResult#consumerToken],
/// Redis 存储, 30 分钟滑动过期); 其余查询接口**只认** `Authorization: Bearer <令牌>`,
/// 身份三元组 `(appId, channel, openId)` 全部从服务端会话取回, 前端不可再自报身份参数,
/// 杜绝伪造他人 openId 查询。
///
/// 查询接口只返回脱敏字段(订单号掩码/金额/时间/门店名/状态), 分页深度限制单页最大 50 条。
@IgnoreAuth
@Validated
@Tag(name = "消费端身份与订单")
@RestController
@RequestMapping("/client/consumer")
@RequiredArgsConstructor
public class ConsumerClientController {

    private final CashierAuthService cashierAuthService;
    private final ConsumerSessionStore consumerSessionStore;
    private final ConsumerOrderService consumerOrderService;

    /// 静默认证: 用 authCode 换 openId/userId, 并下发消费端会话令牌
    ///
    /// 开放版为平台档认证(无商户应用维度), 会话中 appId 留空; 其余身份维度取自认证结果。
    @Operation(summary = "静默认证(用 authCode 换 openId/userId, 并下发消费端会话令牌)")
    @PostMapping("/auth")
    public Result<AuthResult> auth(@RequestBody @Validated CashierAuthParam param) {
        AuthResult result = cashierAuthService.auth(param);
        String token = consumerSessionStore.create(null, param.getChannel(), result.getOpenId());
        result.setConsumerToken(token);
        return Res.ok(result);
    }

    @Operation(summary = "消费记录分页")
    @GetMapping("/order/page")
    public Result<PageResult<ConsumerOrderResult>> orderPage(
            PageParam pageParam,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) String storeNo) {
        return Res.ok(consumerOrderService.page(
                pageParam, consumerSessionStore.requireSession(authorization), storeNo));
    }

    @Operation(summary = "消费汇总(到店数/笔数/累计金额)")
    @GetMapping("/summary")
    public Result<ConsumerSummaryResult> summary(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Res.ok(consumerOrderService.summary(consumerSessionStore.requireSession(authorization)));
    }
}
