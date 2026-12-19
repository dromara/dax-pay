package cn.daxpay.open.channel.ysep.controller.admin;

import cn.daxpay.open.channel.ysep.param.YsepMerchantParam;
import cn.daxpay.open.channel.ysep.service.config.YsepMerchantService;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@PermCode(menuCode = PermCodes.Channel.Merchant.MENU)
@Tag(name = "银盛直连通道商户")
@RestController
@RequestMapping("/admin/ysep/direct-channel-merchant")
@RequiredArgsConstructor
public class YsepDirectChannelMerchantController {

    private final YsepMerchantService merchantService;

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "创建银盛直连通道商户")
    @PostMapping("/create")
    public Result<String> create(@Valid @RequestBody YsepMerchantParam param) {
        return Res.ok(merchantService.create(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改银盛直连通道商户基本信息")
    @PostMapping("/update-basic-info")
    public Result<Void> updateBasicInfo(@Valid @RequestBody YsepMerchantParam param) {
        merchantService.update(param);
        return Res.ok();
    }
}
