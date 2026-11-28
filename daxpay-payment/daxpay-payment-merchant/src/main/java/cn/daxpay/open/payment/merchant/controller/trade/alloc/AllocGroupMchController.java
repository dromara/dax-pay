package cn.daxpay.open.payment.merchant.controller.trade.alloc;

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
import cn.daxpay.open.payment.trade.alloc.group.service.AllocGroupService;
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

/// # 分账组(商户端)
///
/// 面向商户的分账组与成员维护: 组 CRUD、默认组、成员比例、下拉选项。
/// 商户号一律取登录上下文并显式传给服务层(参数不参与, 防越权), 授权沿用分账订单菜单码。
@PermCode(menuCode = PermCodes.Trade.Alloc.MENU)
@Validated
@Tag(name = "分账组(商户端)")
@RestController
@RequestMapping("/mch/alloc-group")
@RequiredArgsConstructor
public class AllocGroupMchController {

    private final AllocGroupService allocGroupService;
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
    @Operation(summary = "新增分账组(该通道商户第一个组自动设为默认)")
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
    @Operation(summary = "删除分账组(默认组需先取消默认, 级联删除成员)")
    @PostMapping("/delete")
    public Result<Void> delete(@Valid @RequestBody AllocGroupIdParam param) {
        allocGroupService.delete(param.getId(), paymentContext.getMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "设为默认组")
    @PostMapping("/set-default")
    public Result<Void> setDefault(@Valid @RequestBody AllocGroupIdParam param) {
        allocGroupService.setDefault(param.getId(), paymentContext.getMchNo());
        return Res.ok();
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "取消默认组")
    @PostMapping("/clear-default")
    public Result<Void> clearDefault(@Valid @RequestBody AllocGroupIdParam param) {
        allocGroupService.clearDefault(param.getId(), paymentContext.getMchNo());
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
    @Operation(summary = "全量覆盖分账组成员(空集合清空全部成员)")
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
