package cn.daxpay.open.channel.wechat.controller.callback;

import cn.daxpay.open.channel.wechat.code.WechatCode;
import cn.daxpay.open.channel.wechat.service.callback.ComplaintCallbackHandleResult;
import cn.daxpay.open.channel.wechat.service.callback.WechatIsvComplaintCallbackService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 微信服务商投诉通知回调控制器
///
/// 服务商投诉回调地址是服务商级(一个地址收全部子商户推送), 路径不带商户号;
/// 不走 Sa-Token 认证, 由 @IgnoreAuth 放行。验签失败应答 400 触发微信重试。
@Tag(name = "微信服务商投诉通知回调控制器")
@RestController
@RequiredArgsConstructor
@RequestMapping("/unipay/callback/wechat/isv")
@IgnoreAuth
public class WechatIsvComplaintCallbackController {

    private final WechatIsvComplaintCallbackService wechatIsvComplaintCallbackService;

    @Operation(summary = "微信服务商投诉通知回调")
    @PostMapping("/complaint")
    public ResponseEntity<String> complaintNotify(HttpServletRequest request) {
        ComplaintCallbackHandleResult result =
                wechatIsvComplaintCallbackService.complaintHandle(request);
        if (result.isSuccess()) {
            return ResponseEntity.ok(WechatCode.NOTIFY_SUCCESS);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(WechatCode.NOTIFY_FAIL);
    }
}
