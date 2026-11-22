package cn.daxpay.open.platform.system.controller.config.infra;

import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import cn.daxpay.open.platform.system.param.config.infra.PlatformDevDebugConfigParam;
import cn.daxpay.open.platform.system.result.config.infra.PlatformDevDebugConfigResult;
import cn.daxpay.open.platform.system.service.config.infra.PlatformDevDebugConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 平台开发调试配置
///
/// 管理仅非生产环境可用的调试开关与模拟服务地址(平台配置-开发调试页签)。
/// 生产模式只读: 查询正常返回, 更新与恢复默认均拒绝。
@PermCode(menuCode = PermCodes.System.PlatformConfig.MENU)
@Validated
@Tag(name = "平台开发调试配置")
@RestController
@RequestMapping("/platform/config/dev-debug")
@RequiredArgsConstructor
public class PlatformDevDebugConfigController {
    private final PlatformDevDebugConfigService devDebugConfigService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "获取开发调试配置")
    @GetMapping("/get")
    public Result<PlatformDevDebugConfigResult> getConfig() {
        return Res.ok(devDebugConfigService.findConfig());
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "更新开发调试配置")
    @PostMapping("/update")
    public Result<Void> updateConfig(@RequestBody @Validated PlatformDevDebugConfigParam param) {
        devDebugConfigService.update(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "恢复开发调试配置默认值")
    @PostMapping("/reset")
    public Result<Void> resetConfig() {
        devDebugConfigService.reset();
        return Res.ok();
    }
}
