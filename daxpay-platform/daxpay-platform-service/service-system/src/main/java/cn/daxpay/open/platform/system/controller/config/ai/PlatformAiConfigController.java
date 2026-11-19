package cn.daxpay.open.platform.system.controller.config.ai;

import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.system.param.config.ai.PlatformAiConfigParam;
import cn.daxpay.open.platform.system.result.config.ai.AiConfigCheckResult;
import cn.daxpay.open.platform.system.result.config.ai.PlatformAiConfigResult;
import cn.daxpay.open.platform.system.service.config.ai.PlatformAiConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/// # 平台AI配置
///
/// 管理大模型接入配置(OpenAI 兼容端点/密钥/模型)
@PermCode(menuCode = PermCodes.System.AiConfig.MENU)
@Validated
@Tag(name = "平台AI配置")
@RestController
@RequestMapping("/platform/config/ai")
@RequiredArgsConstructor
public class PlatformAiConfigController {
    private final PlatformAiConfigService platformAiConfigService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "获取AI配置")
    @GetMapping("/get")
    public Result<PlatformAiConfigResult> getAiConfig() {
        return Res.ok(platformAiConfigService.findAiConfig());
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "检查AI模型连通性")
    @PostMapping("/check")
    public Result<AiConfigCheckResult> check(@RequestBody(required = false) PlatformAiConfigParam param) {
        return Res.ok(platformAiConfigService.check(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "更新AI配置")
    @PostMapping("/update")
    public Result<Void> updateAiConfig(@RequestBody @Validated PlatformAiConfigParam param) {
        platformAiConfigService.updateAiConfig(param);
        return Res.ok();
    }
}
