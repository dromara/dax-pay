package cn.daxpay.open.payment.admin.controller.notify;

import cn.daxpay.open.payment.admin.param.notify.NotifyMessageSendAdminParam;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public Result<Integer> send(@RequestBody NotifyMessageSendAdminParam param) {
        ValidationUtil.validateParam(param);
        return Res.ok(messageAdminService.send(param));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "已发消息分页(按发送批次聚合)")
    @GetMapping("/page")
    public Result<PageResult<NotifyManualMessageResult>> page(PageParam pageParam, NotifyManualMessageQuery query) {
        return Res.ok(messageAdminService.page(pageParam, query));
    }
}
