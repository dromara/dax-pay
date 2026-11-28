package cn.daxpay.open.payment.trade.alloc.group.service;

import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum;
import cn.daxpay.open.payment.trade.alloc.group.bo.AllocGroupAllocBo;
import cn.daxpay.open.payment.trade.alloc.group.bo.AllocGroupAllocItemBo;
import cn.daxpay.open.payment.trade.alloc.group.convert.AllocGroupConvert;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupManager;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupMemberManager;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveService;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupCreateWithMembersParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupMemberItemParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupMemberParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupMembersSaveParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupParam;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupQuery;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupCreateResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupDetailResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupMemberResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupOptionResult;
import cn.daxpay.open.payment.trade.alloc.group.result.AllocGroupResult;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.core.util.TradeNoGenerateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/// # 分账组管理服务
///
/// 分账组与成员的整套维护(运营端/商户端共用), 以及按组分账的成员过滤与比例折算。
///
/// 关键规则:
/// - 组与成员归属同一通道商户; 产品须支持分账(服务商产品拒绝, 与发起分账同口径);
/// - 每通道商户至多一个默认组, 第一个组自动设为默认, 设默认前先清同范围其他默认标记;
/// - 成员只能引用该通道商户下"已绑定"的接收方档案, 比例 0~10000, 合计不超过 10000;
/// - 成员快照(类型/账号/名称/应用号)建组时固化, 档案后续解绑不影响快照, 但分账时按实时绑定状态过滤;
/// - 所有写操作后重算并回写 [AllocGroup#getTotalRatio]。
///
/// 商户端由控制器传入登录商户号(mchNo 非空)强制隔离; 运营端传 null 表示不限商户。
@Slf4j
@Service
@RequiredArgsConstructor
public class AllocGroupService {

    /// 单组成员上限(微信/支付宝/抖音单次接收方上限取保守值)
    private static final int MAX_MEMBERS = 50;

    /// 比例基数(万分比)
    private static final int RATIO_BASE = 10000;

    private final AllocGroupManager allocGroupManager;
    private final AllocGroupMemberManager allocGroupMemberManager;
    private final ChannelMerchantManager channelMerchantManager;
    private final AllocCapabilityService allocCapabilityService;
    private final AllocReceiverArchiveService allocReceiverArchiveService;

    // ===== 分账组 =====

    /// 分页(运营端, 可按 mchNo/channelMchNo 筛选)
    public PageResult<AllocGroupResult> pageForAdmin(PageParam pageParam, AllocGroupQuery query) {
        return this.page(pageParam, query, null);
    }

    /// 分页(商户端, 强制登录商户号)
    public PageResult<AllocGroupResult> pageForMerchant(PageParam pageParam, String mchNo, AllocGroupQuery query) {
        return this.page(pageParam, query, mchNo);
    }

    /// 详情(含成员列表与实时绑定状态; 运营端 mchNo 传 null)
    public AllocGroupDetailResult findById(Long id, String mchNo) {
        AllocGroup group = this.requireGroup(id, mchNo);
        AllocGroupDetailResult result = AllocGroupConvert.CONVERT.toDetailResult(group);
        List<AllocGroupMember> members = allocGroupMemberManager.findAllByGroupId(group.getId());
        result.setMembers(this.toMemberResults(group, members));
        result.setMemberCount(members.size());
        return result;
    }

    /// 新增分账组
    ///
    /// 通道商户必须存在(商户端还须属于当前商户), 产品须支持分账, 组名同通道商户唯一;
    /// 该通道商户下第一个组自动设为默认组。
    @Transactional(rollbackFor = Exception.class)
    public AllocGroupResult create(AllocGroupParam param, String mchNo) {
        AllocGroup entity = this.doCreate(param.getChannelMchNo(), param.getName(), param.getDefaultGroup(), mchNo);
        AllocGroupResult result = AllocGroupConvert.CONVERT.toResult(entity);
        result.setMemberCount(0);
        return result;
    }

    /// 新增分账组并提交成员(同一事务, 任一成员校验失败整组回滚)
    ///
    /// 组字段校验与 [#create] 完全一致; [AllocGroupCreateWithMembersParam#getMembers] 为空等价于仅建空组。
    /// 成员校验与 [#memberAdd] 同口径(归属/已绑定/同组不重复/成员数上限/比例合计), 按提交顺序落库。
    ///
    /// @return 新组的主键与组编号
    @Transactional(rollbackFor = Exception.class)
    public AllocGroupCreateResult createWithMembers(AllocGroupCreateWithMembersParam param, String mchNo) {
        AllocGroup group = this.doCreate(param.getChannelMchNo(), param.getName(), param.getDefaultGroup(), mchNo);
        List<AllocGroupMemberItemParam> items = param.getMembers() == null ? List.of() : param.getMembers();
        if (!items.isEmpty()) {
            // 档案解析与单条添加同口径: 按组所属通道商户的支付产品定位接收方档案表
            ProductEnum product = this.requireAllocProduct(this.requireChannelMerchant(group.getChannelMchNo()));
            List<AllocReceiverArchiveView> archives = allocReceiverArchiveService
                    .listByChannelMchNo(group.getChannelMchNo(), product);
            this.saveMembers(group.getId(), this.validateAndBuildMembers(items, archives));
            this.refreshTotalRatio(group.getId());
        }
        return new AllocGroupCreateResult()
                .setId(group.getId())
                .setGroupNo(group.getGroupNo());
    }

    /// 修改分账组(仅改名称, 通道商户号不可变更)
    @Transactional(rollbackFor = Exception.class)
    public void update(AllocGroupParam param, String mchNo) {
        if (param.getId() == null) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.id.notNull");
        }
        AllocGroup group = this.requireGroup(param.getId(), mchNo);
        // 归属通道商户建组后锁定, 入参带了且不一致直接拒绝
        if (StrUtil.isNotBlank(param.getChannelMchNo())
                && !Objects.equals(param.getChannelMchNo(), group.getChannelMchNo())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupChannelMchMismatch");
        }
        if (allocGroupManager.existsByName(group.getChannelMchNo(), param.getName(), group.getId())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupNameDuplicate");
        }
        group.setName(param.getName());
        allocGroupManager.updateById(group);
    }

    /// 删除分账组(默认组不可删, 需先取消默认; 级联删除全部成员)
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, String mchNo) {
        AllocGroup group = this.requireGroup(id, mchNo);
        if (Boolean.TRUE.equals(group.getDefaultGroup())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupDefaultExists");
        }
        allocGroupMemberManager.deleteByGroupId(group.getId());
        allocGroupManager.deleteById(group.getId());
    }

    /// 设为默认组(先清同通道商户其他默认标记)
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id, String mchNo) {
        AllocGroup group = this.requireGroup(id, mchNo);
        if (Boolean.TRUE.equals(group.getDefaultGroup())) {
            return;
        }
        allocGroupManager.clearDefaultExcept(group.getChannelMchNo(), group.getId());
        group.setDefaultGroup(true);
        allocGroupManager.updateById(group);
    }

    /// 取消默认组(允许该通道商户暂无默认组)
    @Transactional(rollbackFor = Exception.class)
    public void clearDefault(Long id, String mchNo) {
        AllocGroup group = this.requireGroup(id, mchNo);
        if (!Boolean.TRUE.equals(group.getDefaultGroup())) {
            return;
        }
        group.setDefaultGroup(false);
        allocGroupManager.updateById(group);
    }

    // ===== 组成员 =====

    /// 成员列表(附接收方档案实时绑定状态, 非"已绑定"由前端标出)
    public List<AllocGroupMemberResult> memberList(String groupNo, String mchNo) {
        AllocGroup group = this.requireGroupByNo(groupNo, mchNo);
        return this.toMemberResults(group, allocGroupMemberManager.findAllByGroupId(group.getId()));
    }

    /// 添加成员(接收方须属于组所属通道商户且已绑定; 同组不重复; 合计比例不超过 10000)
    @Transactional(rollbackFor = Exception.class)
    public void memberAdd(AllocGroupMemberParam param, String mchNo) {
        if (StrUtil.isBlank(param.getGroupNo())) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.groupNo.notBlank");
        }
        if (param.getReceiverRefId() == null) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.id.notNull");
        }
        AllocGroup group = this.requireGroupByNo(param.getGroupNo(), mchNo);
        ChannelMerchant channelMch = this.requireChannelMerchant(group.getChannelMchNo());
        ProductEnum product = this.requireAllocProduct(channelMch);
        // 接收方必须属于同通道商户(按通道商户的档案表定位)且状态为已绑定
        List<AllocReceiverArchiveView> archives = allocReceiverArchiveService
                .listByChannelMchNo(group.getChannelMchNo(), product);
        AllocReceiverArchiveView archive = this.requireBoundArchive(archives, param.getReceiverRefId());
        if (allocGroupMemberManager.existsByGroupIdAndReceiverRefId(group.getId(), param.getReceiverRefId())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupMemberDuplicate");
        }
        if (allocGroupMemberManager.countByGroupId(group.getId()) >= MAX_MEMBERS) {
            throw new BizInfoException(CommonCode.FAIL_CODE,
                    "pay.error.alloc.receiverCountExceed", MAX_MEMBERS);
        }
        this.checkTotalRatio(allocGroupMemberManager.sumRatioByGroupId(group.getId()), param.getRatio());
        AllocGroupMember member = this.buildMember(archive, param.getRatio());
        member.setGroupId(group.getId());
        allocGroupMemberManager.save(member);
        this.refreshTotalRatio(group.getId());
    }

    /// 成员全量覆盖(提交集合即组最终保留的成员, 空集合清空全部成员)
    ///
    /// 组须存在且属于当前商户(运营端不限); 先按提交集合校验全部成员(与 [#memberAdd] 同口径),
    /// 全部通过后删除旧成员, 再按提交顺序插入新成员(快照从接收方档案取), 最后回写比例合计。
    /// 成员主键随覆盖重建: 分账链路按 receiverRefId 与组编号定位, 不引用成员主键, 重建不影响已建分账单。
    @Transactional(rollbackFor = Exception.class)
    public void membersSave(AllocGroupMembersSaveParam param, String mchNo) {
        if (param.getId() == null) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.id.notNull");
        }
        AllocGroup group = this.requireGroup(param.getId(), mchNo);
        ProductEnum product = this.requireAllocProduct(this.requireChannelMerchant(group.getChannelMchNo()));
        List<AllocReceiverArchiveView> archives = allocReceiverArchiveService
                .listByChannelMchNo(group.getChannelMchNo(), product);
        List<AllocGroupMemberItemParam> items = param.getMembers() == null ? List.of() : param.getMembers();
        // 先校验后动库: 覆盖后旧成员即被整体替换, 故按"替换后的结果集合"校验(等效于对空组逐条添加)
        List<AllocGroupMember> members = this.validateAndBuildMembers(items, archives);
        allocGroupMemberManager.deleteByGroupId(group.getId());
        this.saveMembers(group.getId(), members);
        this.refreshTotalRatio(group.getId());
    }

    /// 修改成员比例(只允许改比例, 合计校验时扣除成员原比例)
    @Transactional(rollbackFor = Exception.class)
    public void memberUpdate(AllocGroupMemberParam param, String mchNo) {
        if (param.getId() == null) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.id.notNull");
        }
        AllocGroupMember member = allocGroupMemberManager.findById(param.getId())
                .orElseThrow(() -> new DataNotExistException("error.common.dataNotExist"));
        AllocGroup group = this.requireGroup(member.getGroupId(), mchNo);
        int otherTotal = allocGroupMemberManager.sumRatioByGroupId(group.getId())
                - (member.getRatio() == null ? 0 : member.getRatio());
        this.checkTotalRatio(otherTotal, param.getRatio());
        member.setRatio(param.getRatio());
        allocGroupMemberManager.updateById(member);
        this.refreshTotalRatio(group.getId());
    }

    /// 移除成员
    @Transactional(rollbackFor = Exception.class)
    public void memberRemove(Long id, String mchNo) {
        AllocGroupMember member = allocGroupMemberManager.findById(id)
                .orElseThrow(() -> new DataNotExistException("error.common.dataNotExist"));
        AllocGroup group = this.requireGroup(member.getGroupId(), mchNo);
        allocGroupMemberManager.deleteById(member.getId());
        this.refreshTotalRatio(group.getId());
    }

    // ===== 下拉与按组发起 =====

    /// 分账组下拉选项(通道商户下; 商户端强制当前商户)
    public List<AllocGroupOptionResult> options(String channelMchNo, String keyword, String mchNo) {
        if (StrUtil.isBlank(channelMchNo)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "validation.field.channelMchNo.notBlank");
        }
        return allocGroupManager.searchOptions(channelMchNo, mchNo, StrUtil.trimToNull(keyword)).stream()
                .map(AllocGroupConvert.CONVERT::toOptionResult)
                .collect(Collectors.toList());
    }

    /// 按分账组解析本次分账的有效明细(单次按组分账与自动分账共用)
    ///
    /// 过滤口径:
    /// 1. 组必须属于订单的通道商户(组编号 + 通道商户号定位);
    /// 2. 剔除接收方档案已不是"已绑定"的成员(档案不存在按未绑定处理);
    /// 3. 个人类型成员且绑定了应用时, 成员应用须与订单支付应用一致; 商户类型恒参与, 无应用维度(空)不拦;
    /// 4. 每成员金额 = 向下取整(可分基数 × 比例 ÷ 10000), 金额为 0 的成员剔除(比例 0 即不参与分账);
    /// 5. 过滤后不重新归一化比例, 尾差留给商户。
    ///
    /// @param groupNo            分账组编号
    /// @param channelMchNo       订单通道商户号
    /// @param orderChannelAppId  订单支付应用(通道应用标识)
    /// @param allocatableAmount  当前可分基数(分): 可退金额 − 已分累计 − 在途分账
    /// @return 命中的分账组与有效明细(至少一条)
    public AllocGroupAllocBo resolveForAlloc(String groupNo, String channelMchNo,
                                             String orderChannelAppId, long allocatableAmount) {
        AllocGroup group = allocGroupManager.findByGroupNoAndChannelMchNo(groupNo, channelMchNo)
                .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE,
                        "pay.error.alloc.groupChannelMchMismatch"));
        ProductEnum product = this.requireAllocProduct(this.requireChannelMerchant(channelMchNo));
        List<AllocGroupMember> members = allocGroupMemberManager.findAllByGroupId(group.getId());
        Map<Long, AllocReceiverArchiveView> archiveMap = allocReceiverArchiveService
                .listByChannelMchNo(channelMchNo, product).stream()
                .collect(Collectors.toMap(AllocReceiverArchiveView::getId, Function.identity(), (a, b) -> a));
        List<AllocGroupAllocItemBo> items = new ArrayList<>();
        for (AllocGroupMember member : members) {
            // 档案已不是已绑定(含档案已删除)不参与
            AllocReceiverArchiveView archive = archiveMap.get(member.getReceiverRefId());
            if (archive == null || !Objects.equals(archive.getStatus(), AllocReceiverStatusEnum.BOUND.getCode())) {
                log.info("分账组成员档案非已绑定, 本次跳过: groupNo={}, receiverRefId={}",
                        group.getGroupNo(), member.getReceiverRefId());
                continue;
            }
            // 个人类型且绑定了应用时须与订单支付应用一致(商户类型恒通过)
            if (this.hasAppDimension(member) && !Objects.equals(member.getChannelAppId(), orderChannelAppId)) {
                log.info("分账组成员绑定应用与订单支付应用不一致, 本次跳过: groupNo={}, receiverRefId={}",
                        group.getGroupNo(), member.getReceiverRefId());
                continue;
            }
            int ratio = member.getRatio() == null ? 0 : member.getRatio();
            long amount = allocatableAmount * ratio / RATIO_BASE;
            if (amount <= 0) {
                continue;
            }
            items.add(new AllocGroupAllocItemBo()
                    .setReceiverRefId(member.getReceiverRefId())
                    .setReceiverType(member.getReceiverType())
                    .setReceiverAccount(member.getReceiverAccount())
                    .setReceiverName(member.getReceiverName())
                    .setChannelAppId(member.getChannelAppId())
                    .setRatio(ratio)
                    .setAmount(amount));
        }
        if (items.isEmpty()) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupNoReceiverAvailable");
        }
        return new AllocGroupAllocBo().setGroup(group).setItems(items);
    }

    // ===== 内部方法 =====

    /// 建组公共实现(创建与带成员创建共用, 校验与落库口径不变)
    ///
    /// 通道商户必须存在(商户端还须属于当前商户), 产品须支持分账, 组名同通道商户唯一;
    /// 该通道商户下第一个组自动设为默认组。
    private AllocGroup doCreate(String channelMchNo, String name, Boolean defaultGroup, String mchNo) {
        if (StrUtil.isBlank(channelMchNo)) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "validation.field.channelMchNo.notBlank");
        }
        ChannelMerchant channelMch = this.requireChannelMerchant(channelMchNo);
        // 商户端强制上下文: 通道商户必须属于当前商户
        if (mchNo != null && !Objects.equals(channelMch.getMchNo(), mchNo)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupChannelMchMismatch");
        }
        this.requireAllocProduct(channelMch);
        if (allocGroupManager.existsByName(channelMchNo, name, null)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupNameDuplicate");
        }
        boolean firstGroup = allocGroupManager.countByChannelMchNo(channelMchNo) == 0;
        AllocGroup entity = new AllocGroup()
                .setChannelMchNo(channelMchNo)
                .setGroupNo(TradeNoGenerateUtil.allocGroup())
                .setName(name)
                .setTotalRatio(0)
                .setDefaultGroup(false);
        // 运营端不装载商户上下文, insert 必须显式 mchNo(禁止链式, 父类 setter 返回父类型)
        entity.setMchNo(channelMch.getMchNo());
        allocGroupManager.save(entity);
        // 第一个组自动设为默认; 显式要求默认同样先清同范围默认标记(与部分唯一索引一致)
        if (firstGroup || Boolean.TRUE.equals(defaultGroup)) {
            this.setDefault(entity.getId(), null);
            // 响应回显默认标记(实体为插入前快照, 未包含后续 setDefault 变更)
            entity.setDefaultGroup(true);
        }
        return entity;
    }

    /// 分页公共实现(forcedMchNo 非空时强制覆盖查询商户号, 商户端隔离)
    private PageResult<AllocGroupResult> page(PageParam pageParam, AllocGroupQuery query, String forcedMchNo) {
        if (forcedMchNo != null) {
            query.setMchNo(forcedMchNo);
        }
        // 前端分页口径为 pageNo/pageSize, 与本平台 PageParam(current/size) 并存: 显式传入时以入参为准
        if (query.getPageNo() != null) {
            pageParam.setCurrent(query.getPageNo());
        }
        if (query.getPageSize() != null) {
            pageParam.setSize(query.getPageSize());
        }
        Page<AllocGroup> page = allocGroupManager.page(pageParam, query);
        List<AllocGroupResult> records = page.getRecords().stream()
                .map(AllocGroupConvert.CONVERT::toResult)
                .collect(Collectors.toList());
        // 成员数批量聚合(单组最多 50 人, 一页最多 10 组, 内存聚合优于逐组 count)
        List<Long> groupIds = records.stream().map(AllocGroupResult::getId).toList();
        Map<Long, Long> countMap = allocGroupMemberManager.findAllByGroupIds(groupIds).stream()
                .collect(Collectors.groupingBy(AllocGroupMember::getGroupId, Collectors.counting()));
        records.forEach(record -> record.setMemberCount(countMap.getOrDefault(record.getId(), 0L).intValue()));
        return new PageResult<AllocGroupResult>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(page.getSize())
                .setCurrent(page.getCurrent());
    }

    /// 成员结果装配(绑定状态按接收方档案实时值, 档案不存在按已解绑处理)
    private List<AllocGroupMemberResult> toMemberResults(AllocGroup group, List<AllocGroupMember> members) {
        Map<Long, AllocReceiverArchiveView> archiveMap = allocReceiverArchiveService
                .listByChannelMchNo(group.getChannelMchNo(), this.requireProduct(group.getChannelMchNo())).stream()
                .collect(Collectors.toMap(AllocReceiverArchiveView::getId, Function.identity(), (a, b) -> a));
        return members.stream().map(member -> {
            AllocGroupMemberResult result = AllocGroupConvert.CONVERT.toMemberResult(member);
            result.setGroupNo(group.getGroupNo());
            String bindStatus = Optional.ofNullable(archiveMap.get(member.getReceiverRefId()))
                    .map(AllocReceiverArchiveView::getStatus)
                    .orElse(AllocReceiverStatusEnum.UNBOUND.getCode());
            result.setBindStatus(bindStatus);
            return result;
        }).collect(Collectors.toList());
    }

    /// 重算并回写成员比例合计
    private void refreshTotalRatio(Long groupId) {
        int totalRatio = allocGroupMemberManager.sumRatioByGroupId(groupId);
        allocGroupManager.updateTotalRatio(groupId, totalRatio);
    }

    /// 合计比例校验(新增: 现有合计 + 本次; 修改: 扣除原比例后的合计 + 本次)
    private void checkTotalRatio(int existingTotal, Integer ratio) {
        if (ratio == null) {
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.ratio.notNull");
        }
        if (ratio < 0) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "validation.field.ratio.min");
        }
        if (ratio > RATIO_BASE) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "validation.field.ratio.max");
        }
        if (existingTotal + ratio > RATIO_BASE) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupRatioExceed");
        }
    }

    /// 批量成员校验与快照装配(带成员创建/成员全量覆盖共用)
    ///
    /// 校验口径与 [#memberAdd] 一致: 接收方须属于该通道商户且已绑定, 同组不重复, 成员数不超过上限,
    /// 比例合计不超过 10000。返回未挂组主键的成员实体, 由调用方补齐 groupId 后落库。
    private List<AllocGroupMember> validateAndBuildMembers(List<AllocGroupMemberItemParam> items,
                                                           List<AllocReceiverArchiveView> archives) {
        if (items.size() > MAX_MEMBERS) {
            throw new BizInfoException(CommonCode.FAIL_CODE,
                    "pay.error.alloc.receiverCountExceed", MAX_MEMBERS);
        }
        Set<Long> receiverRefIds = new HashSet<>(items.size());
        List<AllocGroupMember> members = new ArrayList<>(items.size());
        int totalRatio = 0;
        for (AllocGroupMemberItemParam item : items) {
            if (item == null || item.getReceiverRefId() == null) {
                throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "validation.field.id.notNull");
            }
            AllocReceiverArchiveView archive = this.requireBoundArchive(archives, item.getReceiverRefId());
            if (!receiverRefIds.add(item.getReceiverRefId())) {
                throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupMemberDuplicate");
            }
            this.checkTotalRatio(totalRatio, item.getRatio());
            totalRatio += item.getRatio();
            members.add(this.buildMember(archive, item.getRatio()));
        }
        return members;
    }

    /// 批量落库成员(按提交顺序插入; 组内列表按主键升序, 与提交顺序一致)
    private void saveMembers(Long groupId, List<AllocGroupMember> members) {
        for (AllocGroupMember member : members) {
            member.setGroupId(groupId);
            allocGroupMemberManager.save(member);
        }
    }

    /// 按主键定位组所属通道商户的已绑定接收方档案(档案不存在或非已绑定均拒绝加入)
    private AllocReceiverArchiveView requireBoundArchive(List<AllocReceiverArchiveView> archives, Long receiverRefId) {
        AllocReceiverArchiveView archive = archives.stream()
                .filter(view -> Objects.equals(view.getId(), receiverRefId))
                .findFirst()
                .orElseThrow(() -> new BizInfoException(CommonCode.FAIL_CODE,
                        "pay.error.alloc.groupChannelMchMismatch"));
        if (!Objects.equals(archive.getStatus(), AllocReceiverStatusEnum.BOUND.getCode())) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupReceiverNotBound");
        }
        return archive;
    }

    /// 按档案快照装配成员实体(类型/账号/名称/应用号固化, 档案后续解绑不改写已建组成员)
    private AllocGroupMember buildMember(AllocReceiverArchiveView archive, Integer ratio) {
        return new AllocGroupMember()
                .setReceiverRefId(archive.getId())
                .setReceiverType(archive.getReceiverType())
                .setReceiverAccount(archive.getReceiverAccount())
                .setReceiverName(archive.getReceiverName())
                .setChannelAppId(archive.getChannelAppId())
                .setRatio(ratio);
    }

    /// 成员是否带应用维度(个人类型且绑定了应用的成员, 须与订单支付应用一致)
    private boolean hasAppDimension(AllocGroupMember member) {
        if (Objects.equals(member.getReceiverType(), AllocReceiverTypeEnum.MERCHANT_ID.getCode())) {
            return false;
        }
        return StrUtil.isNotBlank(member.getChannelAppId());
    }

    /// 按主键取组并校验商户归属(mchNo 为 null 表示运营端不限商户)
    private AllocGroup requireGroup(Long id, String mchNo) {
        AllocGroup group = allocGroupManager.findById(id)
                .orElseThrow(() -> new DataNotExistException("pay.error.alloc.groupNotFound"));
        this.checkGroupOwner(group, mchNo);
        return group;
    }

    /// 按组编号取组并校验商户归属
    private AllocGroup requireGroupByNo(String groupNo, String mchNo) {
        AllocGroup group = allocGroupManager.findByGroupNo(groupNo)
                .orElseThrow(() -> new DataNotExistException("pay.error.alloc.groupNotFound"));
        this.checkGroupOwner(group, mchNo);
        return group;
    }

    /// 商户端归属校验(防跨商户读写分账组)
    private void checkGroupOwner(AllocGroup group, String mchNo) {
        if (mchNo != null && !Objects.equals(group.getMchNo(), mchNo)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.groupNotBelong");
        }
    }

    /// 取通道商户
    private ChannelMerchant requireChannelMerchant(String channelMchNo) {
        return channelMerchantManager.findByChannelMchNo(channelMchNo)
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                        "pay.route.error.channelMchNotExist", channelMchNo));
    }

    /// 取通道商户支付产品并校验支持分账(服务商产品与未实现分账策略的通道拒绝)
    private ProductEnum requireAllocProduct(ChannelMerchant channelMch) {
        ProductEnum product = ProductEnum.findByCodeOrNull(channelMch.getProduct());
        // 产品编码为空/未知, 或所属通道未实现分账策略, 均按不支持分账处理
        if (product == null || !allocCapabilityService.supports(product)) {
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.alloc.channelNotSupport");
        }
        return product;
    }

    /// 取通道商户支付产品(仅展示态查询, 产品缺失时按无档案处理)
    private ProductEnum requireProduct(String channelMchNo) {
        return channelMerchantManager.findByChannelMchNo(channelMchNo)
                .map(ChannelMerchant::getProduct)
                .map(ProductEnum::findByCodeOrNull)
                .orElse(null);
    }
}
