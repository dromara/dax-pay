package cn.daxpay.open.payment.trade.order.dao;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.payment.trade.enums.NormalPayOrderStatusEnum;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.param.NormalPayOrderQuery;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// # 普通支付业务单管理器
///
@Repository
public class NormalPayOrderManager extends BaseManager<NormalPayOrderMapper, NormalPayOrder> {

    /// 根据平台业务单号查询（按商户号自动租户隔离）
    public Optional<NormalPayOrder> findByOrderNo(String orderNo) {
        return lambdaQuery()
                .eq(NormalPayOrder::getOrderNo, orderNo)
                .oneOpt();
    }

    /// 根据平台业务单号 + 商户号查询(开放 API 单号解析用, 显式归属条件)
    public Optional<NormalPayOrder> findByOrderNoAndMch(String orderNo, String mchNo) {
        return lambdaQuery()
                .eq(NormalPayOrder::getOrderNo, orderNo)
                .eq(NormalPayOrder::getMchNo, mchNo)
                .oneOpt();
    }

    /// 根据平台业务单号查询(忽略租户, H5 码牌订单状态轮询用)
    @IgnoreTenant
    public Optional<NormalPayOrder> findByOrderNoNotTenant(String orderNo) {
        return lambdaQuery()
                .eq(NormalPayOrder::getOrderNo, orderNo)
                .oneOpt();
    }

    /// 根据业务单号查询（按商户号自动租户隔离）
    public Optional<NormalPayOrder> findByBizOrderNo(String bizOrderNo) {
        return lambdaQuery()
                .eq(NormalPayOrder::getBizOrderNo, bizOrderNo)
                .oneOpt();
    }

    /// 根据业务单号+商户号查询（显式商户维度, 运营端主路径: 运营端忽略租户, 须显式条件防跨商户同单号串单;
    /// 商户端租户已自动隔离, 双条件等值冗余无害）
    public Optional<NormalPayOrder> findByBizOrderNoAndMch(String bizOrderNo, String mchNo) {
        return lambdaQuery()
                .eq(NormalPayOrder::getBizOrderNo, bizOrderNo)
                .eq(NormalPayOrder::getMchNo, mchNo)
                .oneOpt();
    }

    /// 分页查询(管理端), 默认按创建时间倒序
    public Page<NormalPayOrder> page(PageParam pageParam, NormalPayOrderQuery query) {
        Page<NormalPayOrder> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<NormalPayOrder> wrapper = QueryGenerator.generator(query);
        // 默认按创建时间倒序
        wrapper.orderByDesc("create_time");
        return this.page(mpPage, wrapper);
    }

    /// 消费端订单分页(忽略租户: 无商户上下文, 按通道 + openId 隔离)
    ///
    /// 身份来自消费端会话令牌, 仅返回已支付订单; storeNo 非空时限定单店(门店详情页),
    /// 为空时查全部(消费记录页)。
    ///
    /// 不按通道应用 appId 过滤(订单 `channel_app_id` 是通道应用 appId, 如支付宝为
    /// alipay_direct_app.ali_app_id, 与收银台小程序 appId 可能不同——支付宝 userId 跨应用一致,
    /// 支付仍会成功, 按小程序 appId 过滤会导致查不到历史订单);
    /// 微信 openid 是 appId 域内值, 跨应用不会碰撞, 仅按 channel + openid 过滤不会串号。
    @IgnoreTenant
    public Page<NormalPayOrder> pageByConsumer(PageParam pageParam, String channel,
                                               String openId, String storeNo) {
        Page<NormalPayOrder> mpPage = MpUtil.getMpPage(pageParam);
        return this.page(mpPage, Wrappers.<NormalPayOrder>lambdaQuery()
                .eq(NormalPayOrder::getChannel, channel)
                .eq(NormalPayOrder::getOpenid, openId)
                .eq(NormalPayOrder::getStatus, NormalPayOrderStatusEnum.PAID.getCode())
                .eq(StrUtil.isNotBlank(storeNo), NormalPayOrder::getStoreNo, storeNo)
                .orderByDesc(NormalPayOrder::getPayTime));
    }

    /// 消费端已支付订单(忽略租户), 按支付时间倒序取前 limit 条
    ///
    /// 用于「常去的店」聚合与「我的」汇总: 消费者维度数据量有限, 内存聚合避免自定义 SQL
    /// 与租户拦截器冲突; limit 上限由调用方控制。
    ///
    /// 不按通道应用 appId 过滤, 原因同 [#pageByConsumer]。
    @IgnoreTenant
    public List<NormalPayOrder> findPaidByConsumer(String channel, String openId, int limit) {
        return lambdaQuery()
                .eq(NormalPayOrder::getChannel, channel)
                .eq(NormalPayOrder::getOpenid, openId)
                .eq(NormalPayOrder::getStatus, NormalPayOrderStatusEnum.PAID.getCode())
                .isNotNull(NormalPayOrder::getStoreNo)
                .orderByDesc(NormalPayOrder::getPayTime)
                .last("limit " + limit)
                .list();
    }
}
