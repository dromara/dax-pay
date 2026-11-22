package cn.daxpay.open.payment.unipay.client.controller;

import cn.daxpay.open.payment.unipay.client.result.ConsumerStoreResult;
import cn.daxpay.open.payment.unipay.client.result.ConsumerStoreStatResult;
import cn.daxpay.open.payment.unipay.client.service.ConsumerOrderService;
import cn.daxpay.open.payment.unipay.client.service.ConsumerSessionStore;
import cn.daxpay.open.payment.unipay.client.service.ConsumerStoreService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 消费端门店(公开)
///
/// 供收银台小程序「门店详情 / 常去的店」调用, 无需登录态。
/// 只返回展示字段(店名/LOGO/门头照/地址/电话/经纬度), 不含 mchNo/appId;
/// 门店与码牌一对多, 买单必须现场扫店内码牌, 此接口不提供买单入口。
///
/// 门店详情为完全公开接口, 由网关/运维侧按 IP 维度限流防刷, 应用内不重复实现限流器。
///
/// 「常去的店」([#visited])按消费订单聚合, 必须携带 `Authorization: Bearer <消费端会话令牌>`
/// (令牌由 `POST /client/consumer/auth` 下发), 身份三元组从服务端会话取回, 不接受前端自报。
@IgnoreAuth
@Validated
@Tag(name = "消费端门店")
@RestController
@RequestMapping("/client/store")
@RequiredArgsConstructor
public class StoreClientController {

    private final ConsumerStoreService consumerStoreService;
    private final ConsumerOrderService consumerOrderService;
    private final ConsumerSessionStore consumerSessionStore;

    @Operation(summary = "门店详情(按门店号, 仅返回启用门店)")
    @GetMapping("/get")
    public Result<ConsumerStoreResult> get(
            @NotBlank(message = "{validation.field.storeNo.notBlank}") String storeNo) {
        return Res.ok(consumerStoreService.getByStoreNo(storeNo));
    }

    @Operation(summary = "常去的店(按消费聚合)")
    @GetMapping("/visited")
    public Result<List<ConsumerStoreStatResult>> visited(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return Res.ok(consumerOrderService.visited(consumerSessionStore.requireSession(authorization)));
    }
}
