package cn.daxpay.open.payment.app.admin.service.trade;

import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupCreateWithMembersParam;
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
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 小程序管理端-分账组服务
///
/// 薄壳转发至 [AllocGroupService], 仅做端侧入口隔离, 不承载业务逻辑。
/// 运营端不装载商户上下文, 商户号由调用方固定传 null(组归属由通道商户反推)。
@Service
@RequiredArgsConstructor
public class AppAdminAllocGroupService {

    private final AllocGroupService allocGroupService;

    /// 分页查询(运营端)
    public PageResult<AllocGroupResult> pageForAdmin(PageParam pageParam, AllocGroupQuery query) {
        return allocGroupService.pageForAdmin(pageParam, query);
    }

    /// 详情查询(含成员)
    public AllocGroupDetailResult findById(Long id, String mchNo) {
        return allocGroupService.findById(id, mchNo);
    }

    /// 新增分账组
    public AllocGroupResult create(AllocGroupParam param, String mchNo) {
        return allocGroupService.create(param, mchNo);
    }

    /// 新增分账组并提交成员
    public AllocGroupCreateResult createWithMembers(AllocGroupCreateWithMembersParam param, String mchNo) {
        return allocGroupService.createWithMembers(param, mchNo);
    }

    /// 修改分账组(仅改名称)
    public void update(AllocGroupParam param, String mchNo) {
        allocGroupService.update(param, mchNo);
    }

    /// 删除分账组(级联删除成员)
    public void delete(Long id, String mchNo) {
        allocGroupService.delete(id, mchNo);
    }

    /// 分账组成员列表(附接收方实时绑定状态)
    public List<AllocGroupMemberResult> memberList(String groupNo, String mchNo) {
        return allocGroupService.memberList(groupNo, mchNo);
    }

    /// 添加分账组成员
    public void memberAdd(AllocGroupMemberParam param, String mchNo) {
        allocGroupService.memberAdd(param, mchNo);
    }

    /// 修改分账组成员比例
    public void memberUpdate(AllocGroupMemberParam param, String mchNo) {
        allocGroupService.memberUpdate(param, mchNo);
    }

    /// 移除分账组成员
    public void memberRemove(Long id, String mchNo) {
        allocGroupService.memberRemove(id, mchNo);
    }

    /// 全量覆盖分账组成员
    public void membersSave(AllocGroupMembersSaveParam param, String mchNo) {
        allocGroupService.membersSave(param, mchNo);
    }

    /// 分账组下拉选项
    public List<AllocGroupOptionResult> options(String channelMchNo, String keyword, String mchNo) {
        return allocGroupService.options(channelMchNo, keyword, mchNo);
    }
}
