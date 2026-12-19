package cn.daxpay.open.payment.admin.controller.notify;

import cn.daxpay.open.payment.admin.param.notify.NotifyMessageRevokeParam;
import cn.daxpay.open.payment.admin.param.notify.NotifyMessageSendAdminParam;
import cn.daxpay.open.payment.admin.result.notify.NotifyEventResult;
import cn.daxpay.open.payment.admin.service.notify.NotifyMessageAdminService;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.core.util.ValidationUtil;
import cn.daxpay.open.platform.notify.param.message.NotifyManualMessageQuery;
import cn.daxpay.open.platform.notify.result.message.NotifyManualMessageResult;
import cn.daxpay.open.platform.notify.result.message.NotifyMessageRecipientResult;
import cn.daxpay.open.platform.notify.result.message.NotifySendReport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 站内消息(运营端)
///
/// 运营手工定向发送与发送台账. 与公告的分工:
/// 公告承担"一类端/全部商户"的广播(新用户可见历史), 本端点承担"某商户/某几个人"的点对点投递.
/// 群发请求在本层被拦截并引导到公告, 不做消息扇出.
@PermCode(menuCode = PermCodes.System.NotifyMessage.MENU)
@Validated
@Tag(name = "站内消息(运营端)")
@RestController
@RequestMapping("/notify/message")
@RequiredArgsConstructor
public class NotifyMessageAdminController {

    private final NotifyMessageAdminService messageAdminService;

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "发送站内消息")
    @PostMapping("/send")
    public Result<NotifySendReport> send(@RequestBody NotifyMessageSendAdminParam param) {
        ValidationUtil.validateParam(param);
        return Res.ok(messageAdminService.send(param));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "用户通知分页(按发送批次聚合)")
    @GetMapping("/page")
    public Result<PageResult<NotifyManualMessageResult>> page(PageParam pageParam, NotifyManualMessageQuery query) {
        return Res.ok(messageAdminService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "站内通知事件目录")
    @GetMapping("/event-catalog")
    public Result<List<NotifyEventResult>> eventCatalog() {
        return Res.ok(messageAdminService.eventCatalog());
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "站内通知事件的实际投递及阅读记录")
    @GetMapping("/event-delivery-page")
    public Result<PageResult<NotifyEventResult.Delivery>> eventDeliveryPage(
            PageParam pageParam, @RequestParam String eventCode, @RequestParam(required = false) String bizNo,
            @RequestParam(required = false) Long userId, @RequestParam(required = false) String readState) {
        return Res.ok(messageAdminService.eventDeliveryPage(pageParam, eventCode, bizNo, userId, readState));
    }

    /// 收件人明细是台账的批次下钻: 已撤回批次照常可查(撤回只影响收件人侧可见性), 保证阅读率分母稳定.
    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "收件人明细分页(按批次号下钻)")
    @GetMapping("/recipient-page")
    public Result<PageResult<NotifyMessageRecipientResult>> recipientPage(PageParam pageParam,
            @NotBlank(message = "{validation.field.messageBizNo.notBlank}") String bizNo, String readState) {
        return Res.ok(messageAdminService.recipientPage(pageParam, bizNo, readState));
    }

    /// 只允许撤回运营端手工发送的消息: 系统事件消息由业务事实驱动, 撤回会造成对账混乱.
    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "撤回消息批次(整批对收件人隐藏)")
    @PostMapping("/revoke")
    public Result<Void> revoke(@RequestBody NotifyMessageRevokeParam param) {
        ValidationUtil.validateParam(param);
        messageAdminService.revoke(param.getBizNo());
        return Res.ok();
    }
}
