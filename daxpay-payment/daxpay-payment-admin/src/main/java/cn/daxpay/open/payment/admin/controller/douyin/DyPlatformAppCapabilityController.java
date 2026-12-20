package cn.daxpay.open.payment.admin.controller.douyin;

import cn.daxpay.open.payment.douyin.result.DyCapabilityOption;
import cn.daxpay.open.payment.douyin.service.platform.DyPlatformAppCapabilityService;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/// # 抖音商户应用可绑定的支付能力
@PermCode(menuCode = PermCodes.Payment.Douyin.PlatformApp.MENU)
@Validated
@Tag(name = "抖音支付能力候选")
@RestController
@RequestMapping("/admin/douyin/platform-app-capability")
@RequiredArgsConstructor
public class DyPlatformAppCapabilityController {

    private final DyPlatformAppCapabilityService dyPlatformAppCapabilityService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "按产品查询可绑定能力候选")
    @GetMapping("/list-supported-capabilities")
    public Result<List<DyCapabilityOption>> listSupportedCapabilities(
            @NotBlank(message = "{validation.field.product.notBlank}")
            @Parameter(description = "支付产品编码") String product) {
        return Res.ok(dyPlatformAppCapabilityService.listSupportedCapabilities(product));
    }
}
