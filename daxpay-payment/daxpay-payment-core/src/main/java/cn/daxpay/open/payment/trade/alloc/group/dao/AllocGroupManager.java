package cn.daxpay.open.payment.trade.alloc.group.dao;

import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroup;
import cn.daxpay.open.payment.trade.alloc.group.param.AllocGroupQuery;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// # 分账组管理器
///
@Repository
public class AllocGroupManager extends BaseManager<AllocGroupMapper, AllocGroup> {

    /// 根据分账组编号查询
    public Optional<AllocGroup> findByGroupNo(String groupNo) {
        return findByField(AllocGroup::getGroupNo, groupNo);
    }

    /// 根据分账组编号 + 通道商户号查询(按组发起分账的定位口径)
    public Optional<AllocGroup> findByGroupNoAndChannelMchNo(String groupNo, String channelMchNo) {
        return lambdaQuery()
                .eq(AllocGroup::getGroupNo, groupNo)
                .eq(AllocGroup::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 查询通道商户下的默认组
    public Optional<AllocGroup> findDefaultByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(AllocGroup::getChannelMchNo, channelMchNo)
                .eq(AllocGroup::getDefaultGroup, true)
                .oneOpt();
    }

    /// 通道商户下组名是否已存在(排除指定主键, 修改重名校验用)
    public boolean existsByName(String channelMchNo, String name, Long excludeId) {
        return lambdaQuery()
                .eq(AllocGroup::getChannelMchNo, channelMchNo)
                .eq(AllocGroup::getName, name)
                .ne(excludeId != null, AllocGroup::getId, excludeId)
                .exists();
    }

    /// 统计通道商户下的分账组数(判首个组自动设默认)
    public long countByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(AllocGroup::getChannelMchNo, channelMchNo)
                .count();
    }

    /// 分页查询(keyword 对组名称/组编号 OR LIKE)
    public Page<AllocGroup> page(PageParam pageParam, AllocGroupQuery query) {
        Page<AllocGroup> mpPage = MpUtil.getMpPage(pageParam, AllocGroup.class);
        LambdaQueryWrapper<AllocGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(query.getMchNo()), AllocGroup::getMchNo, query.getMchNo());
        wrapper.eq(StrUtil.isNotBlank(query.getChannelMchNo()), AllocGroup::getChannelMchNo, query.getChannelMchNo());
        String keyword = StrUtil.trimToNull(query.getKeyword());
        if (keyword != null) {
            wrapper.and(w -> w.like(AllocGroup::getName, keyword)
                    .or().like(AllocGroup::getGroupNo, keyword));
        }
        wrapper.orderByDesc(AllocGroup::getDefaultGroup);
        wrapper.orderByDesc(AllocGroup::getId);
        return this.page(mpPage, wrapper);
    }

    /// 下拉选项查询(通道商户下, 默认组在前; 上限 50 条防超大商户)
    public List<AllocGroup> searchOptions(String channelMchNo, String mchNo, String keyword) {
        return listLimit(50, q -> {
            q.eq(AllocGroup::getChannelMchNo, channelMchNo);
            q.eq(StrUtil.isNotBlank(mchNo), AllocGroup::getMchNo, mchNo);
            if (StrUtil.isNotBlank(keyword)) {
                q.and(w -> w.like(AllocGroup::getName, keyword)
                        .or().like(AllocGroup::getGroupNo, keyword));
            }
            q.orderByDesc(AllocGroup::getDefaultGroup);
            q.orderByDesc(AllocGroup::getId);
        });
    }

    /// 清除通道商户下除指定组外的默认标记(设默认前先行, 与部分唯一索引 uk_pay_alloc_group_default 一致)
    public boolean clearDefaultExcept(String channelMchNo, Long exceptId) {
        return lambdaUpdate()
                .set(AllocGroup::getDefaultGroup, false)
                .eq(AllocGroup::getChannelMchNo, channelMchNo)
                .eq(AllocGroup::getDefaultGroup, true)
                .ne(exceptId != null, AllocGroup::getId, exceptId)
                .update();
    }

    /// 回写成员比例合计(成员增删改后调用)
    public boolean updateTotalRatio(Long groupId, int totalRatio) {
        return lambdaUpdate()
                .set(AllocGroup::getTotalRatio, totalRatio)
                .eq(AllocGroup::getId, groupId)
                .update();
    }
}
