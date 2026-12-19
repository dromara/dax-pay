package cn.daxpay.open.channel.wechat.controller.isv;

import cn.daxpay.open.channel.wechat.client.WechatChannelClient;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvConfigAssembler;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.channel.wechat.param.isv.WechatIsvChannelMerchantCreateParam;
import cn.daxpay.open.channel.wechat.result.isv.WechatIsvChannelMerchantResult;
import cn.daxpay.open.channel.wechat.service.isv.WechatIsvChannelMerchantService;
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

/// # 微信服务商通道商户管理
///
@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@Validated
@Tag(name = "微信服务商通道商户管理")
@RestController
@RequestMapping("/admin/wechat/isv-channel-merchant")
@RequiredArgsConstructor
public class WechatIsvChannelMerchantController {

    private final WechatIsvChannelMerchantService wechatIsvChannelMerchantService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "根据通道商户号查询微信服务商通道商户配置")
    @GetMapping("/find-by-channel-mch-no")
    public Result<WechatIsvChannelMerchantResult> findByChannelMchNo(
            @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}") String channelMchNo) {
        return Res.ok(wechatIsvChannelMerchantService.findByChannelMchNo(channelMchNo));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "创建微信服务商通道商户")
    @PostMapping("/create")
    public Result<String> create(@RequestBody @Validated WechatIsvChannelMerchantCreateParam param) {
        return Res.ok(wechatIsvChannelMerchantService.create(param));
    }

    private final WechatChannelClient channelClient;
    private final WechatIsvConfigAssembler configAssembler;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询微信特约商户最大分账比例（万分比）")
    @GetMapping("/query-max-ratio")
    public Result<Integer> queryMaxRatio(
            @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}") String channelMchNo) {
        var binding = wechatIsvChannelMerchantService.findByChannelMchNo(channelMchNo);
        if (!ProductEnum.WECHAT_ISV.getCode().equals(binding.getProduct())) {
            // 微信服务商：不允许跨产品查询
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.channel.channelMerchantNotExist");
        }
        // 只需服务商证书和已绑定的特约商户号，无需支付应用
        var credential = configAssembler.buildCallbackConfig(binding.getMchNo(), channelMchNo);
        var result = channelClient.queryMaxRatio(credential);
        if (result == null || result.getCode() != 0 || result.getData() == null
                || result.getData() < 0 || result.getData() > 10000) {
            // 微信服务商：查询最大分账比例失败
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.channel.wechat.maxRatioQueryFailed");
        }
        return Res.ok(result.getData());
    }
}
