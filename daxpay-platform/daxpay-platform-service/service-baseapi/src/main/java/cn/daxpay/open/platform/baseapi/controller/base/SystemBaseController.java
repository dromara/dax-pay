package cn.daxpay.open.platform.baseapi.controller.base;

import cn.daxpay.open.platform.baseapi.service.base.SystemBaseService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/// # 系统基础接口
///
@Validated
@Tag(name = "系统基础接口")
@RestController
@RequiredArgsConstructor
public class SystemBaseController {

    private final SystemBaseService systemBaseService;

    @IgnoreAuth(login = true)
    @Operation(summary = "回声测试(必须要进行登录)")
    @GetMapping("/auth/echo")
    public String authEcho(String msg){
        return "echo:  "+msg;
    }

    @IgnoreAuth
    @Operation(summary = "系统信息")
    @GetMapping("/info")
    public Map<String, Object> info(){
        return systemBaseService.info();
    }

}
