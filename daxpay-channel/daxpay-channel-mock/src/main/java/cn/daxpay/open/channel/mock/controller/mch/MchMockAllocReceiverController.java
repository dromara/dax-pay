package cn.daxpay.open.channel.mock.controller.mch;

import cn.daxpay.open.channel.mock.service.alloc.MockAllocReceiverAdminService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/// # Mock 模拟通道分账接收方管理（商户端）
///
/// mock 的接收方报备(新增/绑定/解绑/删除/别名)只在运营端维护, 商户端本期只需要
/// 「发起分账选已报备接收方」的选项数据源, 因此本控制器只承担下拉选项端点;
/// 形态对齐 [cn.daxpay.open.channel.douyin.controller.direct.MchDouyinDirectAllocReceiverController]。
/// 商户号一律取自 [PaymentContext]，忽略请求中的 mchNo，防越权。
/// 随 [cn.daxpay.open.channel.mock.MockChannelApp] 仅 DEV 装配, PROD 下端点不存在。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "Mock模拟通道分账接收方管理(商户端)")
@RestController
@RequestMapping("/mch/mock/alloc-receiver")
@RequiredArgsConstructor
public class MchMockAllocReceiverController {

    private final MockAllocReceiverAdminService allocReceiverService;
    private final PaymentContext paymentContext;

    /// 当前登录商户号（上下文必有；缺则视为会话异常）
    private String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 商户上下文缺失
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.assist.mchContextMissing");
        }
        return mchNo;
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账接收方下拉选项(远程搜索, 仅已绑定)")
    @GetMapping("/options")
    public Result<List<AllocReceiverArchiveView>> options(
            @RequestParam @NotBlank(message = "{validation.field.channelMchNo.notBlank}") String channelMchNo,
            @RequestParam(required = false) String keyword) {
        // 商户号强制取自上下文，服务内校验通道商户归属当前商户
        return Res.ok(allocReceiverService.options(requireMchNo(), channelMchNo, keyword));
    }
}
