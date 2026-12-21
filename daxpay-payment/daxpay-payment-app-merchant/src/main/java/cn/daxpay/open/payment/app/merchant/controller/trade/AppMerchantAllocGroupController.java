package cn.daxpay.open.payment.app.merchant.controller.trade;

import cn.daxpay.open.payment.app.merchant.service.trade.AppMerchantAllocGroupService;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupCreateWithMembersParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupIdParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupMemberParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupMembersSaveParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupQuery;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupCreateResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupDetailResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupMemberResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupOptionResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupResult;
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

import java.util.List;

/// # 分账组(商户移动端)
///
/// 商户移动端分账组镜像, 对应商户 Web 版 [cn.daxpay.open.payment.merchant.controller.trade.alloc.AllocGroupMchController];
/// 业务编排委托 [AppMerchantAllocGroupService]（薄壳转发 [cn.daxpay.open.payment.trade.alloc.group.service.AllocGroupService]）。
/// 商户号一律取自 [PaymentContext] 并显式传给服务层(参数不参与, 防越权), 授权沿用分账订单菜单码。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "分账组(商户移动端)")
@RestController
@RequestMapping("/app-mch/alloc-group")
@RequiredArgsConstructor
public class AppMerchantAllocGroupController {

    private final AppMerchantAllocGroupService allocGroupService;
    private final PaymentContext paymentContext;

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账组分页(当前商户)")
    @GetMapping("/page")
    public Result<PageResult<AllocGroupResult>> page(PageParam pageParam, AllocGroupQuery query) {
        return Res.ok(allocGroupService.pageForMerchant(pageParam, paymentContext.getMchNo(), query));
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账组详情(含成员)")
    @GetMapping("/get-by-id")
    public Result<AllocGroupDetailResult> findById(
            @NotNull(message = "{validation.field.id.notNull}") Long id) {
        return Res.ok(allocGroupService.findById(id, paymentContext.getMchNo()));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增分账组")
    @PostMapping("/create")
    public Result<AllocGroupResult> create(@Valid @RequestBody AllocGroupParam param) {
        return Res.ok(allocGroupService.create(param, paymentContext.getMchNo()));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "新增分账组并提交成员(同一事务, 任一成员校验失败整组回滚)")
    @PostMapping("/create-with-members")
    public Result<AllocGroupCreateResult> createWithMembers(
            @Valid @RequestBody AllocGroupCreateWithMembersParam param) {
        return Res.ok(allocGroupService.createWithMembers(param, paymentContext.getMchNo()));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改分账组(仅改名称)")
    @PostMapping("/update")
    public Result<Void> update(@Valid @RequestBody AllocGroupParam param) {
        allocGroupService.update(param, paymentContext.getMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "删除分账组(级联删除成员)")
    @PostMapping("/delete")
    public Result<Void> delete(@Valid @RequestBody AllocGroupIdParam param) {
        allocGroupService.delete(param.getId(), paymentContext.getMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账组成员列表(附接收方实时绑定状态)")
    @GetMapping("/member-list")
    public Result<List<AllocGroupMemberResult>> memberList(
            @NotBlank(message = "{validation.field.groupNo.notBlank}") String groupNo) {
        return Res.ok(allocGroupService.memberList(groupNo, paymentContext.getMchNo()));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "添加分账组成员")
    @PostMapping("/member-add")
    public Result<Void> memberAdd(@Valid @RequestBody AllocGroupMemberParam param) {
        allocGroupService.memberAdd(param, paymentContext.getMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "修改分账组成员比例")
    @PostMapping("/member-update")
    public Result<Void> memberUpdate(@Valid @RequestBody AllocGroupMemberParam param) {
        allocGroupService.memberUpdate(param, paymentContext.getMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "移除分账组成员")
    @PostMapping("/member-remove")
    public Result<Void> memberRemove(@Valid @RequestBody AllocGroupIdParam param) {
        allocGroupService.memberRemove(param.getId(), paymentContext.getMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "更新分账组成员", description = "提交的名单将替换全部成员，传空名单会清空。")
    @PostMapping("/members-save")
    public Result<Void> membersSave(@Valid @RequestBody AllocGroupMembersSaveParam param) {
        allocGroupService.membersSave(param, paymentContext.getMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.VIEW)
    @Operation(summary = "分账组下拉选项")
    @GetMapping("/options")
    public Result<List<AllocGroupOptionResult>> options(
            @NotBlank(message = "{validation.field.channelMchNo.notBlank}") String channelMchNo,
            String keyword) {
        return Res.ok(allocGroupService.options(channelMchNo, keyword, paymentContext.getMchNo()));
    }
}
