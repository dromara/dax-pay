package cn.daxpay.open.channel.wechat.controller.appadmin;

import cn.daxpay.open.channel.wechat.param.isv.WechatIsvChannelMerchantCreateParam;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvChannelMerchantService;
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

/// # 微信服务商通道商户管理(小程序管理端镜像)
///
/// 对应 admin 版 [WechatIsvChannelMerchantController], 镜像创建通道商户及查询最大分账比例端点, 复用同一 Service 与权限码。
@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@Validated
@Tag(name = "小程序管理端-微信服务商通道商户管理")
@RestController
@RequestMapping("/app-admin/wechat/isv/channel-merchant")
@RequiredArgsConstructor
public class AppAdminWechatIsvChannelMerchantController {

    private final WechatIsvChannelMerchantService wechatIsvChannelMerchantService;

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "创建微信服务商通道商户")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Validated WechatIsvChannelMerchantCreateParam param) {
        wechatIsvChannelMerchantService.create(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询微信特约商户最大分账比例（万分比）")
    @GetMapping("/query-max-ratio")
    public Result<Integer> queryMaxRatio(
            @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}") String channelMchNo) {
        return Res.ok(wechatIsvChannelMerchantService.queryMaxRatio(channelMchNo));
    }
}
