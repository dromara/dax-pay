package cn.daxpay.open.payment.trade.abnormal.dao;

import cn.daxpay.open.payment.trade.abnormal.entity.AbnormalOrder;
import cn.daxpay.open.payment.trade.abnormal.enums.AbnormalHandleStatusEnum;
import cn.daxpay.open.payment.trade.abnormal.param.AbnormalOrderQuery;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 异常订单管理器
///
@Repository
public class AbnormalOrderManager extends BaseManager<AbnormalOrderMapper, AbnormalOrder> {

    /// 分页查询
    public Page<AbnormalOrder> page(PageParam pageParam, AbnormalOrderQuery query) {
        Page<AbnormalOrder> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<AbnormalOrder> wrapper = QueryGenerator.generator(query);
        wrapper.lambda().orderByDesc(AbnormalOrder::getId);
        return this.page(mpPage, wrapper);
    }

    /// 按主键+商户号查询(商户端显式数据隔离校验)
    ///
    /// 与商户端列表的强制 mchNo 口径一致, 不依赖 TenantLine 兜底
    public Optional<AbnormalOrder> findByIdAndMchNo(Long id, String mchNo) {
        return lambdaQuery()
                .eq(AbnormalOrder::getId, id)
                .eq(AbnormalOrder::getMchNo, mchNo)
                .oneOpt();
    }

    /// 查交易当前的待处理异常单(部分唯一索引保证至多一条)
    public Optional<AbnormalOrder> findPendingByTradeNo(String tradeNo) {
        return lambdaQuery()
                .eq(AbnormalOrder::getTradeNo, tradeNo)
                .eq(AbnormalOrder::getHandleStatus, AbnormalHandleStatusEnum.PENDING.getCode())
                .oneOpt();
    }

    /// 查交易当前的待处理异常单(忽略租户, AI 运营端工具查询专用; 部分唯一索引保证至多一条)
    @IgnoreTenant
    public Optional<AbnormalOrder> findPendingByTradeNoNotTenant(String tradeNo) {
        return lambdaQuery()
                .eq(AbnormalOrder::getTradeNo, tradeNo)
                .eq(AbnormalOrder::getHandleStatus, AbnormalHandleStatusEnum.PENDING.getCode())
                .oneOpt();
    }

    /// 批量查交易的待处理异常单(列表标识用; 同一交易至多一条)
    public List<AbnormalOrder> findPendingByTradeNos(Collection<String> tradeNos) {
        if (CollUtil.isEmpty(tradeNos)) {
            return List.of();
        }
        return lambdaQuery()
                .in(AbnormalOrder::getTradeNo, tradeNos)
                .eq(AbnormalOrder::getHandleStatus, AbnormalHandleStatusEnum.PENDING.getCode())
                .list();
    }

    /// 批量查交易的待处理异常单(忽略租户, 运营端跨商户列表专用)
    @IgnoreTenant
    public List<AbnormalOrder> findPendingByTradeNosNotTenant(Collection<String> tradeNos) {
        if (CollUtil.isEmpty(tradeNos)) {
            return List.of();
        }
        return lambdaQuery()
                .in(AbnormalOrder::getTradeNo, tradeNos)
                .eq(AbnormalOrder::getHandleStatus, AbnormalHandleStatusEnum.PENDING.getCode())
                .list();
    }
}
