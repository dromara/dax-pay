package cn.daxpay.open.channel.wechat.controller.callback;

import cn.daxpay.open.channel.wechat.code.WechatCode;
import cn.daxpay.open.channel.wechat.service.callback.ComplaintCallbackHandleResult;
import cn.daxpay.open.channel.wechat.service.callback.WechatComplaintCallbackService;
import cn.daxpay.open.channel.wechat.service.callback.WechatPayCallbackService;
import cn.daxpay.open.channel.wechat.service.callback.WechatRefundCallbackService;
import cn.daxpay.open.channel.wechat.service.callback.WechatTransferCallbackService;
import cn.daxpay.open.payment.common.context.MerchantContextLoader;
import cn.daxpay.open.payment.common.exception.CallbackBusyException;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.Supplier;

/// # 微信支付回调通知控制器
///
/// 微信异步通知入口(支付/退款/转账), 不走 Sa-Token 认证(由 @IgnoreAuth 注解放行)。
/// URL 中的 channelMchNo 用于回调时组装凭证验签(微信 body 加密, 验签前无法解析)。
///
/// 应答口径: 微信 v3 以 HTTP 状态码判定是否重发(仅 2xx 视为成功)。
/// 支付、退款处理失败及交易或转账争锁失败应答 HTTP 500 触发重发。
@Tag(name = "微信支付回调通知控制器")
@RestController
@RequiredArgsConstructor
@RequestMapping("/unipay/callback/{mchNo}/{channelMchNo}/wechat")
@IgnoreAuth
public class WechatCallbackController {

    private final MerchantContextLoader merchantContextLoader;
    private final WechatPayCallbackService wechatPayCallbackService;
    private final WechatRefundCallbackService wechatRefundCallbackService;
    private final WechatTransferCallbackService wechatTransferCallbackService;
    private final WechatComplaintCallbackService wechatComplaintCallbackService;

    /// 微信支付回调(直连)
    @Operation(summary = "微信支付回调")
    @PostMapping("/pay")
    public ResponseEntity<String> payNotify(@PathVariable("mchNo") String mchNo,
                                            @PathVariable("channelMchNo") String channelMchNo,
                                            HttpServletRequest request) {
        merchantContextLoader.bindMchNoForCallback(mchNo);
        return answerTrade(() -> wechatPayCallbackService.payHandle(mchNo, channelMchNo, request));
    }

    /// 微信退款回调(直连)
    @Operation(summary = "微信退款回调")
    @PostMapping("/refund")
    public ResponseEntity<String> refundNotify(@PathVariable("mchNo") String mchNo,
                                               @PathVariable("channelMchNo") String channelMchNo,
                                               HttpServletRequest request) {
        merchantContextLoader.bindMchNoForCallback(mchNo);
        return answerTrade(() -> wechatRefundCallbackService.refundHandle(mchNo, channelMchNo, request));
    }

    /// 微信支付回调(服务商)
    @Operation(summary = "微信服务商支付回调")
    @PostMapping("/isv/pay")
    public ResponseEntity<String> isvPayNotify(@PathVariable("mchNo") String mchNo,
                                               @PathVariable("channelMchNo") String channelMchNo,
                                               HttpServletRequest request) {
        merchantContextLoader.bindMchNoForCallback(mchNo);
        return answerTrade(() -> wechatPayCallbackService.isvPayHandle(mchNo, channelMchNo, request));
    }

    /// 微信退款回调(服务商)
    @Operation(summary = "微信服务商退款回调")
    @PostMapping("/isv/refund")
    public ResponseEntity<String> isvRefundNotify(@PathVariable("mchNo") String mchNo,
                                                  @PathVariable("channelMchNo") String channelMchNo,
                                                  HttpServletRequest request) {
        merchantContextLoader.bindMchNoForCallback(mchNo);
        return answerTrade(() -> wechatRefundCallbackService.isvRefundHandle(mchNo, channelMchNo, request));
    }

    /// 微信转账回调(直连, 转账无服务商模式)
    @Operation(summary = "微信转账回调")
    @PostMapping("/transfer")
    public ResponseEntity<String> transferNotify(@PathVariable("mchNo") String mchNo,
                                                 @PathVariable("channelMchNo") String channelMchNo,
                                                 HttpServletRequest request) {
        merchantContextLoader.bindMchNoForCallback(mchNo);
        return answer(() -> wechatTransferCallbackService.transferHandle(mchNo, channelMchNo, request));
    }

    /// 微信投诉通知回调(直连)
    ///
    /// 投诉回调是"薄通知", 受理后只建任务异步拉取; 验签/解密失败应答 400 触发微信重试,
    /// 重复通知与全局开关关闭场景应答 200 结束投递。
    @Operation(summary = "微信投诉通知回调")
    @PostMapping("/complaint")
    public ResponseEntity<String> complaintNotify(@PathVariable("mchNo") String mchNo,
                                                  @PathVariable("channelMchNo") String channelMchNo,
                                                  HttpServletRequest request) {
        merchantContextLoader.bindMchNoForCallback(mchNo);
        ComplaintCallbackHandleResult result =
                wechatComplaintCallbackService.complaintHandle(mchNo, channelMchNo, request);
        if (result.isSuccess()) {
            return ResponseEntity.ok(WechatCode.NOTIFY_SUCCESS);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(WechatCode.NOTIFY_FAIL);
    }

    /// 支付、退款返回失败时应答非 2xx，保留通道重投。
    static ResponseEntity<String> answerTrade(Supplier<String> handler) {
        ResponseEntity<String> result = answer(handler);
        if (result.getStatusCode().is2xxSuccessful() && WechatCode.NOTIFY_FAIL.equals(result.getBody())) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(WechatCode.NOTIFY_FAIL);
        }
        return result;
    }

    /// 回调应答包装: 抢锁失败应答 HTTP 500 触发微信重发, 其余分支原样 200
    ///
    /// 微信 v3 仅非 2xx 才重发, 抢锁失败若仍应答 200 等于丢弃本次通知(订单只能等定时同步兜底)。
    private static ResponseEntity<String> answer(Supplier<String> handler) {
        try {
            return ResponseEntity.ok(handler.get());
        } catch (CallbackBusyException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(WechatCode.NOTIFY_FAIL);
        }
    }
}
