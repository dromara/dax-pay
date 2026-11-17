package cn.daxpay.open.payment.admin.controller.merchant.config;

import cn.daxpay.open.payment.merchant.param.config.MchProductConfigEnableParam;
import cn.daxpay.open.payment.merchant.result.config.MchProductConfigResult;
import cn.daxpay.open.payment.merchant.service.config.MchProductConfigService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/// # 商户支付产品授权配置(运营端)
///
/// 平台对单个商户的通道/产品授权: 无显式配置时默认放行(仅受平台产品总闸约束),
/// 显式配置用于平台开通或封禁; 「恢复默认」即删除显式配置。
@PermCode(menuCode = PermCodes.Merchant.ProductConfig.MENU)
@Validated
@Tag(name = "商户支付产品授权配置")
@RestController
@RequestMapping("/admin/mch/product-config")
@RequiredArgsConstructor
public class MchProductConfigAdminController {

    private final MchProductConfigService mchProductConfigService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询商户支付产品授权(全通道产品全集, 含生效结果与来源)")
    @GetMapping("/all-by-mch-no")
    public Result<List<MchProductConfigResult>> findAllByMchNo(
            @NotBlank(message = "{validation.field.mchNo.notBlank}") String mchNo) {
        return Res.ok(mchProductConfigService.findAllByMchNo(mchNo));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "更新单个产品可用状态(平台开通/封禁, upsert)")
    @PostMapping("/update-enable")
    public Result<Void> updateEnable(@RequestBody @Validated MchProductConfigEnableParam param) {
        mchProductConfigService.updateEnable(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "恢复默认放行(删除显式配置)")
    @PostMapping("/reset-inherit")
    public Result<Void> resetInherit(
            @NotBlank(message = "{validation.field.mchNo.notBlank}") @RequestParam String mchNo,
            @NotBlank(message = "{validation.field.channel.notBlank}") @RequestParam String channel,
            @NotBlank(message = "{validation.field.product.notBlank}") @RequestParam String product) {
        mchProductConfigService.resetInherit(mchNo, channel, product);
        return Res.ok();
    }
}
