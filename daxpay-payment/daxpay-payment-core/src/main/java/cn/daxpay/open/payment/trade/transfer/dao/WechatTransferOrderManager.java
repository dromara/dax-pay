package cn.daxpay.open.payment.trade.transfer.dao;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.handler.type.JsonbStringTypeHandler;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.annotation.IgnoreTenant;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.payment.trade.enums.PayFundStatusEnum;
import cn.daxpay.open.payment.trade.transfer.entity.WechatTransferOrder;
import cn.daxpay.open.payment.trade.transfer.param.WechatTransferOrderQuery;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/// # 微信转账单管理器
///
@Repository
public class WechatTransferOrderManager
        extends BaseManager<WechatTransferOrderMapper, WechatTransferOrder> {

    /// 根据平台转账单号查询
    public Optional<WechatTransferOrder> findByTransferNo(String transferNo) {
        return findByField(WechatTransferOrder::getTransferNo, transferNo);
    }

    /// 根据平台转账单号查询(忽略租户, 确认收款页引导读用)
    @IgnoreTenant
    public Optional<WechatTransferOrder> findByTransferNoNotTenant(String transferNo) {
        return findByField(WechatTransferOrder::getTransferNo, transferNo);
    }

    /// 根据商户转账号和商户号查询(幂等查重主路径, 同一商户下唯一)
    public Optional<WechatTransferOrder> findByBizTransferNo(String bizTransferNo, String mchNo) {
        return lambdaQuery()
                .eq(WechatTransferOrder::getBizTransferNo, bizTransferNo)
                .eq(WechatTransferOrder::getMchNo, mchNo)
                .oneOpt();
    }

    /// 根据主键查询
    public Optional<WechatTransferOrder> findById(Long id) {
        return super.findById(id);
    }

    /// 分页查询(管理端), 默认按创建时间倒序
    public Page<WechatTransferOrder> page(PageParam pageParam, WechatTransferOrderQuery query) {
        Page<WechatTransferOrder> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<WechatTransferOrder> wrapper = QueryGenerator.generator(query);
        // 默认按创建时间倒序
        wrapper.orderByDesc("create_time");
        return this.page(mpPage, wrapper);
    }

    /// CAS 式状态更新：仅当当前状态在 expectFrom 集合内时才更新，保证原子性
    ///
    /// SQL 语义：`UPDATE pay_transfer_order_wechat SET status=?, ... WHERE id=? AND status IN (...)`。
    /// 微信特有字段 [transferBody] 随状态一并回写(拉起确认参数, 处理中时写入)。
    public boolean casUpdateStatus(WechatTransferOrder order, Set<String> expectFrom) {
        return lambdaUpdate()
                .eq(WechatTransferOrder::getId, order.getId())
                .in(WechatTransferOrder::getStatus, expectFrom)
                .set(WechatTransferOrder::getStatus, order.getStatus())
                .set(WechatTransferOrder::getFinishTime, order.getFinishTime())
                .set(WechatTransferOrder::getOutTransferNo, order.getOutTransferNo())
                .set(WechatTransferOrder::getTransferBody, order.getTransferBody())
                .set(WechatTransferOrder::getErrorMsg, order.getErrorMsg())
                .set(WechatTransferOrder::getErrorKey, order.getErrorKey())
                // jsonb 列须显式指定类型处理器, 否则 varchar 参数会被 PG 拒绝
                .set(WechatTransferOrder::getErrorArgs, order.getErrorArgs(),
                        "typeHandler=" + JsonbStringTypeHandler.class.getName())
                .setSql("version = version + 1")
                .update();
    }

    /// 处理中窄字段条件更新: 仅当状态仍为 processing 时回写通道单号与微信特有字段, 避免覆写已终态记录
    public boolean casUpdateProcessing(Long id, String outTransferNo, String transferBody, String wxAppId) {
        return lambdaUpdate()
                .eq(WechatTransferOrder::getId, id)
                .eq(WechatTransferOrder::getStatus, PayFundStatusEnum.PROCESSING.getCode())
                .set(WechatTransferOrder::getOutTransferNo, outTransferNo)
                .set(Objects.nonNull(transferBody), WechatTransferOrder::getTransferBody, transferBody)
                .set(Objects.nonNull(wxAppId), WechatTransferOrder::getWxAppId, wxAppId)
                .setSql("version = version + 1")
                .update();
    }
}
