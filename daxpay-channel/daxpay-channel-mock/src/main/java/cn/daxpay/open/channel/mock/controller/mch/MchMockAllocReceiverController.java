package cn.daxpay.open.channel.mock.controller.mch;

import cn.daxpay.open.channel.mock.param.alloc.MockAllocReceiverBindParam;
import cn.daxpay.open.channel.mock.param.alloc.MockAllocReceiverCreateParam;
import cn.daxpay.open.channel.mock.param.alloc.MockAllocReceiverQuery;
import cn.daxpay.open.channel.mock.result.alloc.MockAllocReceiverResult;
import cn.daxpay.open.channel.mock.service.alloc.MockAllocReceiverAdminService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/// # Mock 模拟通道分账接收方管理（商户端）
///
/// 商户自助维护 mock 接收方档案(与运营端同一套状态机与失败留痕语义),
/// 形态对齐 [cn.daxpay.open.channel.douyin.controller.direct.MchDouyinDirectAllocReceiverController]。
/// 商户号一律取自 [PaymentContext]，忽略请求中的 mchNo；
/// 所有按 id 的写操作在服务层先校验记录归属当前商户，防越权。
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
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<PageResult<MockAllocReceiverResult>> page(PageParam pageParam, MockAllocReceiverQuery query) {
        return Res.ok(allocReceiverService.page(pageParam, query, requireMchNo()));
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

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增并绑定接收方(同步调通道, 失败记录保留)")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Validated MockAllocReceiverCreateParam param) {
        allocReceiverService.create(param, requireMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "重新绑定(绑定失败/已解绑状态)")
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody @Validated MockAllocReceiverBindParam param) {
        allocReceiverService.bind(param, requireMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "解绑(已绑定状态, 保留记录)")
    @PostMapping("/unbind")
    public Result<Void> unbind(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        allocReceiverService.unbind(id, requireMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除(仅绑定失败/已解绑状态)")
    @PostMapping("/delete")
    public Result<Void> delete(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        allocReceiverService.delete(id, requireMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改别名(本地备注, 不上送通道; 留空即清空)")
    @PostMapping("/update-alias")
    public Result<Void> updateAlias(@NotNull(message = "{validation.field.id.notNull}") Long id,
                                    @Size(max = 50, message = "{validation.field.alias.size}") String alias) {
        allocReceiverService.updateAlias(id, alias, requireMchNo());
        return Res.ok();
    }
}
