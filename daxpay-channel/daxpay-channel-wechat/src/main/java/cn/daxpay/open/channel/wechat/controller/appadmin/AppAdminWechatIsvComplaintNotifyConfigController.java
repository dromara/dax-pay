package cn.daxpay.open.channel.wechat.controller.appadmin;

import cn.daxpay.open.channel.wechat.param.complaint.WechatIsvComplaintNotifyToggleParam;
import cn.daxpay.open.channel.wechat.result.complaint.WechatComplaintNotifyConfigResult;
import cn.daxpay.open.channel.wechat.service.complaint.WechatIsvComplaintNotifyConfigService;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 微信服务商投诉回调配置管理(小程序管理端镜像)
///
/// 对应 admin 版 [cn.daxpay.open.channel.wechat.controller.complaint.WechatIsvComplaintNotifyConfigController],
/// 全端点镜像, 复用同一 [WechatIsvComplaintNotifyConfigService] 与权限码。
/// 服务商投诉通知地址为服务商级(一个地址收全部子商户推送), 开关为平台级, 无商户入参。
@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@Validated
@Tag(name = "小程序管理端-微信服务商投诉回调配置管理")
@RestController
@RequestMapping("/app-admin/wechat/isv/complaint-notify-config")
@RequiredArgsConstructor
public class AppAdminWechatIsvComplaintNotifyConfigController {

    private final WechatIsvComplaintNotifyConfigService wechatIsvComplaintNotifyConfigService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询服务商投诉回调配置")
    @GetMapping("/get")
    public Result<WechatComplaintNotifyConfigResult> get() {
        return Res.ok(wechatIsvComplaintNotifyConfigService.get());
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "切换服务商投诉回调开关")
    @PostMapping("/toggle")
    public Result<Void> toggle(@RequestBody @Validated WechatIsvComplaintNotifyToggleParam param) {
        wechatIsvComplaintNotifyConfigService.toggle(param);
        return Res.ok();
    }
}
