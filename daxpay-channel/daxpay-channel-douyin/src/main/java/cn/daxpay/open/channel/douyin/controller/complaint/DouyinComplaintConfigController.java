package cn.daxpay.open.channel.douyin.controller.complaint;

import cn.daxpay.open.channel.douyin.client.resp.DouyinComplaintCallbackUrlResp;
import cn.daxpay.open.channel.douyin.service.payment.complaint.DouyinComplaintConfigService;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 抖音投诉回调地址配置
///
/// 投诉回调地址由主应用生成(指向本平台 `/unipay/callback/{mchNo}/{channelMchNo}/douyin/complaint`),
/// 经本控制器查询抖音商户后台当前配置并一键回填。
/// 运营端无商户上下文, 商户号由通道商户号反查, 不从上下文猜。
@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@Validated
@Tag(name = "抖音投诉回调地址配置")
@RestController
@RequestMapping("/admin/douyin/complaint")
@RequiredArgsConstructor
public class DouyinComplaintConfigController {

    private final DouyinComplaintConfigService douyinComplaintConfigService;
    private final ChannelMerchantManager channelMerchantManager;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询抖音投诉回调地址")
    @GetMapping("/callback-url")
    public Result<DouyinComplaintCallbackUrlResp> queryCallbackUrl(
            @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}") String channelMchNo) {
        String mchNo = this.requireMchNo(channelMchNo);
        return Res.ok(douyinComplaintConfigService.query(mchNo, channelMchNo));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "回填抖音投诉回调地址")
    @PostMapping("/callback-url/save")
    public Result<DouyinComplaintCallbackUrlResp> saveCallbackUrl(
            @NotBlank(message = "{validation.field.channelMerchantNo.notBlank}") String channelMchNo) {
        String mchNo = this.requireMchNo(channelMchNo);
        return Res.ok(douyinComplaintConfigService.save(mchNo, channelMchNo));
    }

    /// 通道商户号反查商户号(通道商户号全局唯一)
    private String requireMchNo(String channelMchNo) {
        return channelMerchantManager.lambdaQuery()
                .eq(ChannelMerchant::getChannelMchNo, channelMchNo)
                .oneOpt()
                .map(ChannelMerchant::getMchNo)
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
    }
}
