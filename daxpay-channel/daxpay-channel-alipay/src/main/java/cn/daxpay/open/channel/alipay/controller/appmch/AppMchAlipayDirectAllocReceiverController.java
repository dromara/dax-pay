package cn.daxpay.open.channel.alipay.controller.appmch;

import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAllocReceiverManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAllocReceiver;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverBindParam;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverCreateParam;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverQuery;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverSyncParam;
import cn.daxpay.open.channel.alipay.result.direct.AlipayDirectAllocReceiverResult;
import cn.daxpay.open.channel.alipay.result.direct.AlipayDirectAllocReceiverSyncResult;
import cn.daxpay.open.channel.alipay.service.direct.AlipayDirectAllocReceiverService;
import cn.daxpay.open.channel.alipay.service.direct.AlipayDirectAllocReceiverSyncService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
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

/// # 支付宝直连分账接收方管理（商户移动端）
///
/// 对照商户 Web 版 [MchAlipayDirectAllocReceiverController]，路径前缀 `/app-mch/alipay/direct-alloc-receiver`。
/// 商户号一律取自 [PaymentContext]，忽略请求中的 mchNo，防越权。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "支付宝直连分账接收方管理(商户移动端)")
@RestController
@RequestMapping("/app-mch/alipay/direct-alloc-receiver")
@RequiredArgsConstructor
public class AppMchAlipayDirectAllocReceiverController {

    private final AlipayDirectAllocReceiverService allocReceiverService;
    private final AlipayDirectAllocReceiverSyncService syncService;
    private final AlipayDirectAllocReceiverManager allocReceiverManager;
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

    /// 校验接收方记录归属当前商户（TenantLine 兜底之外的显式防越权）
    private AlipayDirectAllocReceiver loadOwned(Long id) {
        AlipayDirectAllocReceiver entity = allocReceiverManager.findById(id)
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.DATA_NOT_EXIST,
                        "error.common.dataNotExist", id));
        if (!Objects.equals(entity.getMchNo(), this.requireMchNo())) {
            // 记录不属于当前商户，按不存在处理避免信息泄露
            throw new BizInfoException(CommonErrorCode.DATA_NOT_EXIST,
                    "error.common.dataNotExist", id);
        }
        return entity;
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public Result<PageResult<AlipayDirectAllocReceiverResult>> page(PageParam pageParam,
                                                                    AlipayDirectAllocReceiverQuery query) {
        // 强制当前商户，忽略客户端传入的 mchNo
        query.setMchNo(requireMchNo());
        return Res.ok(allocReceiverService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "查询单条(详情页)")
    @GetMapping("/find-by-id")
    public Result<AlipayDirectAllocReceiverResult> findById(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        // 归属校验复用 loadOwned(非本商户按不存在处理), 单次查询直接转换避免重复读库
        return Res.ok(this.loadOwned(id).toResult());
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "预览选定应用的通道分账接收方差异")
    @GetMapping("/sync-preview")
    public Result<List<AlipayDirectAllocReceiverSyncResult.Item>> syncPreview(
            @RequestParam @NotBlank(message = "{validation.field.channelMchNo.notBlank}") String channelMchNo,
            @RequestParam @NotNull(message = "{validation.field.appRefId.notNull}") Long appRefId) {
        return Res.ok(syncService.preview(requireMchNo(), channelMchNo, appRefId));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "确认同步选定的分账接收方差异")
    @PostMapping("/sync-apply")
    public Result<AlipayDirectAllocReceiverSyncResult> syncApply(
            @RequestBody @Validated AlipayDirectAllocReceiverSyncParam param) {
        param.setMchNo(requireMchNo());
        return Res.ok(syncService.apply(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增并绑定接收方(同步调通道, 失败记录保留)")
    @PostMapping("/create")
    public Result<Void> create(@RequestBody @Validated AlipayDirectAllocReceiverCreateParam param) {
        // 强制当前商户；服务内部校验通道商户归属与该商户号一致
        param.setMchNo(requireMchNo());
        allocReceiverService.create(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "重新绑定(绑定失败/已解绑状态, 可更换绑定所用应用)")
    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody @Validated AlipayDirectAllocReceiverBindParam param) {
        this.loadOwned(param.getId());
        allocReceiverService.bind(param);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "解绑(已绑定状态, 保留记录)")
    @PostMapping("/unbind")
    public Result<Void> unbind(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        this.loadOwned(id);
        allocReceiverService.unbind(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除(仅绑定失败/已解绑状态)")
    @PostMapping("/delete")
    public Result<Void> delete(@NotNull(message = "{validation.field.id.notNull}") Long id) {
        this.loadOwned(id);
        allocReceiverService.delete(id);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改别名(本地备注, 不上送通道; 留空即清空)")
    @PostMapping("/update-alias")
    public Result<Void> updateAlias(@NotNull(message = "{validation.field.id.notNull}") Long id,
                                    @Size(max = 50, message = "{validation.field.alias.size}") String alias) {
        this.loadOwned(id);
        allocReceiverService.updateAlias(id, alias);
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账接收方下拉选项")
    @GetMapping("/options")
    public Result<List<AllocReceiverArchiveView>> options(
            @RequestParam @NotBlank(message = "{validation.field.channelMchNo.notBlank}") String channelMchNo,
            @RequestParam(required = false) String keyword) {
        // 商户号强制取自上下文，服务内校验通道商户归属当前商户
        return Res.ok(allocReceiverService.options(requireMchNo(), channelMchNo, keyword));
    }
}
