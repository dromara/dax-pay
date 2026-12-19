package cn.daxpay.open.channel.ysep.controller.merchant;

import cn.daxpay.open.channel.ysep.service.config.YsepKeyConfigService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// 商户端仅读取本人名下的上游身份，不下发证书及密码。
@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@RestController
@Validated
@RequestMapping("/mch/ysep/direct-channel-merchant")
@RequiredArgsConstructor
public class MchYsepDirectChannelMerchantController {

    private final PaymentContext paymentContext;
    private final YsepKeyConfigService keyConfigService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查看银盛直连通道商户基本信息")
    @GetMapping("/basic-info")
    public Result<BasicInfo> basicInfo(
            @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}") String channelMchNo) {
        String mchNo = paymentContext.getMchNo();
        if (StrUtil.isBlank(mchNo)) {
            throw new BizInfoException("pay.error.assist.mchContextMissing");
        }
        var config = keyConfigService.findOwned(mchNo, channelMchNo);
        return Res.ok(new BasicInfo(channelMchNo, config.getProduct(), config.getSponsorMchNo(),
                config.getPayeeMchNo(), config.getBusinessCode()));
    }

    public record BasicInfo(String channelMchNo, String product, String sponsorMchNo, String payeeMchNo,
                            String businessCode) {}
}
