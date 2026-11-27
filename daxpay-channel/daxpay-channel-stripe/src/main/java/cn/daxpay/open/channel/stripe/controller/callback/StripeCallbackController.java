package cn.daxpay.open.channel.stripe.controller.callback;

import cn.daxpay.open.channel.stripe.code.StripePayCode;
import cn.daxpay.open.channel.stripe.service.callback.StripePayCallbackService;
import cn.daxpay.open.channel.stripe.service.callback.StripeRefundCallbackService;
import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.Supplier;

/// # Stripe 支付回调通知控制器
///
/// Stripe 异步通知入口(支付/退款), 不走 Sa-Token 认证(由 @IgnoreAuth 注解放行)。
/// URL 中的 channelMchNo 用于回调时组装凭证验签(Stripe 回调验签前无法解析订单号)。
///
/// 应答口径: Stripe 仅以 HTTP 状态码判定是否重发(2xx 视为成功, body 不参与判定),
/// 故回调抢锁失败([CallbackBusyException])时统一应答 HTTP 500 触发重发, 其余分支保持 200。
@Tag(name = "Stripe 支付回调通知控制器")
@RestController
@RequestMapping("/unipay/callback/{mchNo}/{channelMchNo}/stripe")
@RequiredArgsConstructor
@IgnoreAuth
public class StripeCallbackController {

    private final MerchantContextLoader merchantContextLoader;
    private final StripePayCallbackService payCallbackService;
    private final StripeRefundCallbackService refundCallbackService;

    /// Stripe 支付回调
    @Operation(summary = "Stripe 支付回调")
    @PostMapping("/pay")
    public ResponseEntity<String> payNotify(@PathVariable("mchNo") String mchNo,
                                            @PathVariable("channelMchNo") String channelMchNo,
                                            HttpServletRequest request) {
        merchantContextLoader.bindMchNoForCallback(mchNo);
        return this.answer(() -> payCallbackService.payHandle(mchNo, channelMchNo, request));
    }

    /// Stripe 退款回调
    @Operation(summary = "Stripe 退款回调")
    @PostMapping("/refund")
    public ResponseEntity<String> refundNotify(@PathVariable("mchNo") String mchNo,
                                               @PathVariable("channelMchNo") String channelMchNo,
                                               HttpServletRequest request) {
        merchantContextLoader.bindMchNoForCallback(mchNo);
        return this.answer(() -> refundCallbackService.refundHandle(mchNo, channelMchNo, request));
    }

    /// 回调应答包装: 抢锁失败应答 HTTP 500 触发 Stripe 重发, 其余分支原样 200
    ///
    /// Stripe 仅非 2xx 才重发, 抢锁失败若仍应答 200 等于丢弃本次通知(body 为 "{}" 无失败语义)。
    private ResponseEntity<String> answer(Supplier<String> handler) {
        try {
            return ResponseEntity.ok(handler.get());
        } catch (CallbackBusyException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(StripePayCode.NOTIFY_FAIL);
        }
    }
}
