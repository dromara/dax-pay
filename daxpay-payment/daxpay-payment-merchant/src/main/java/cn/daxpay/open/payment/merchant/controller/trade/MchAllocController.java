package cn.daxpay.open.payment.merchant.controller.trade;

import cn.daxpay.open.payment.merchant.service.trade.MchAllocService;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveService;
import cn.daxpay.open.payment.trade.alloc.param.AllocReceiverLedgerQuery;
import cn.daxpay.open.payment.trade.alloc.result.AllocReceiverLedgerResult;
import cn.daxpay.open.payment.trade.alloc.result.export.AllocOrderExportResult;
import cn.daxpay.open.platform.common.excel.ExcelUtils;
import cn.daxpay.open.platform.core.annotation.OperateLog;
import cn.daxpay.open.platform.core.enums.common.OperateLogType;
import jakarta.servlet.http.HttpServletResponse;
import cn.daxpay.open.payment.trade.alloc.param.AllocFinishParam;
import cn.daxpay.open.payment.trade.alloc.param.AllocOrderQuery;
import cn.daxpay.open.payment.trade.alloc.param.AllocParam;
import cn.daxpay.open.payment.trade.alloc.result.AllocCreateResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocPreviewResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocDetailResult;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// # 分账订单(商户端)
///
/// 面向商户后端的分账订单管理。强制当前商户隔离(租户过滤), 发起分账商户号由登录上下文决定。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "分账订单(商户端)")
@RestController
@RequestMapping("/mch/alloc")
@RequiredArgsConstructor
public class MchAllocController {

    private final MchAllocService mchAllocService;

    private final AllocReceiverArchiveService receiverArchiveService;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账接收方跨产品分页")
    @GetMapping("/receiver-page")
    public Result<PageResult<AllocReceiverLedgerResult>> receiverPage(PageParam pageParam, AllocReceiverLedgerQuery query) {
        query.setMchNo(mchAllocService.requireMchNo());
        return Res.ok(receiverArchiveService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.EXPORT)
    @Operation(summary = "导出分账订单")
    @OperateLog(title = "导出分账订单", businessType = OperateLogType.EXPORT, saveParam = false)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AllocOrderQuery query) {
        ExcelUtils.validateExportTimeRange(query.getCreateTimeStart(), query.getCreateTimeEnd());
        // 分账订单。沿用列表的筛选和排序。
        ExcelUtils.exportPaged(AllocOrderExportResult.class, "export.alloc_order.fileName", response,
                (pageNo, size) -> mchAllocService.page(new PageParam(pageNo, size), query),
                rows -> rows.stream().map(AllocOrderExportResult::from).toList());
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账订单分页")
    @GetMapping("/page")
    public Result<PageResult<AllocOrderResult>> page(PageParam pageParam, AllocOrderQuery query) {
        return Res.ok(mchAllocService.page(pageParam, query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账订单详情")
    @GetMapping("/get-by-id")
    public Result<AllocOrderResult> findById(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(mchAllocService.findById(id));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账明细列表")
    @GetMapping("/detail")
    public Result<java.util.List<AllocDetailResult>> details(
            @NotBlank(message = "{validation.field.allocNo.notBlank}") String allocNo) {
        return Res.ok(mchAllocService.details(allocNo));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "分账预览")
    @PostMapping("/preview")
    public Result<AllocPreviewResult> preview(@Valid @RequestBody AllocParam param) {
        return Res.ok(mchAllocService.preview(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "发起分账")
    @PostMapping("/create")
    public Result<AllocCreateResult> create(@Valid @RequestBody AllocParam param) {
        return Res.ok(mchAllocService.create(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "发起分账完结(多次分账收尾, 解冻剩余资金)")
    @PostMapping("/finish")
    public Result<AllocCreateResult> finish(@Valid @RequestBody AllocFinishParam param) {
        return Res.ok(mchAllocService.finish(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "同步分账状态")
    @PostMapping("/sync")
    public Result<Void> sync(
            @NotBlank(message = "{validation.field.allocNo.notBlank}") String allocNo) {
        mchAllocService.sync(allocNo);
        return Res.ok();
    }
}
