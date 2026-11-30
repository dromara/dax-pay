package cn.daxpay.open.channel.wechat.controller.appadmin;

import cn.daxpay.open.channel.wechat.param.complaint.WechatComplaintNotifyToggleParam;
import cn.daxpay.open.channel.wechat.result.complaint.WechatComplaintNotifyConfigResult;
import cn.daxpay.open.channel.wechat.service.complaint.WechatComplaintNotifyConfigService;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 微信投诉回调配置管理(小程序管理端镜像)
///
/// 对应 admin 版 [cn.daxpay.open.channel.wechat.controller.complaint.WechatComplaintNotifyConfigController],
/// 全端点镜像, 复用同一 [WechatComplaintNotifyConfigService] 与权限码。
/// 商户级投诉回调开关: 开启时向微信注册投诉通知地址, 关闭时注销。
@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@Validated
@Tag(name = "小程序管理端-微信投诉回调配置管理")
@RestController
@RequestMapping("/app-admin/wechat/complaint-notify-config")
@RequiredArgsConstructor
public class AppAdminWechatComplaintNotifyConfigController {

    private final WechatComplaintNotifyConfigService wechatComplaintNotifyConfigService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询投诉回调配置")
    @GetMapping("/get")
    public Result<WechatComplaintNotifyConfigResult> get(
            @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}") String channelMchNo) {
        return Res.ok(wechatComplaintNotifyConfigService.get(channelMchNo));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "切换投诉回调开关")
    @PostMapping("/toggle")
    public Result<Void> toggle(@RequestBody @Validated WechatComplaintNotifyToggleParam param) {
        wechatComplaintNotifyConfigService.toggle(param);
        return Res.ok();
    }
}
