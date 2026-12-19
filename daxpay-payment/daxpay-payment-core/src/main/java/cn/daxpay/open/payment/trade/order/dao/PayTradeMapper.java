package cn.daxpay.open.payment.trade.order.dao;

import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import com.baomidou.mybatisplus.core.metadata.IPage;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.OffsetDateTime;

/// # 资金交易凭证 Mapper
///
@Mapper
public interface PayTradeMapper extends DaxJoinMapper<PayTrade> {

    @Select("""
            SELECT t.* FROM pay_close_retry r
            JOIN pay_trade t ON t.trade_no=r.trade_no AND t.mch_no=r.mch_no AND t.trade_type=r.trade_type
            WHERE r.trade_type=#{type} AND r.deleted=false AND r.status='waiting' AND r.next_retry_time <= #{now}
              AND t.deleted=false AND t.status='processing'
            ORDER BY r.next_retry_time, r.id
            """)
    IPage<PayTrade> dueRetries(IPage<PayTrade> page, @Param("type") String type, @Param("now") OffsetDateTime now);

    @Update("""
            UPDATE pay_close_retry SET status='finished', next_retry_time=NULL, version=version+1, last_modified_time=now()
            WHERE trade_no=#{tradeNo} AND mch_no=#{mchNo} AND deleted=false AND status<>'finished'
            """)
    int finishRetry(@Param("tradeNo") String tradeNo, @Param("mchNo") String mchNo);

    /// 查询普通支付已超时但仍处理中的资金交易(兜底定时任务用)
    ///
    /// trade_type=normal, status=processing, 容器 pay_normal_order.expired_time &lt; now。
    /// 条数由首参 [IPage] 经分页插件追加方言 limit，勿在 SQL 写死 LIMIT。
    @Select("""
            SELECT t.*
            FROM pay_trade t
            WHERE t.trade_type = 'normal'
              AND t.deleted=false
              AND NOT EXISTS (SELECT 1 FROM pay_close_retry r WHERE r.trade_no=t.trade_no AND r.deleted=false)
              AND t.status = 'processing'
              AND EXISTS (
                  SELECT 1 FROM pay_normal_order o
                  WHERE o.id = t.container_id
                    AND o.deleted = false
                    AND o.expired_time < #{now}
              )
            ORDER BY t.create_time ASC
            """)
    IPage<PayTrade> findNormalTimeoutTrades(IPage<PayTrade> page, @Param("now") OffsetDateTime now);

    /// 查询网关支付已超时但仍处理中的资金交易(兜底定时任务用)
    ///
    /// trade_type=gateway, status=processing, 容器 pay_gateway_order.expired_time &lt; now。
    /// 条数由首参 [IPage] 经分页插件追加方言 limit，勿在 SQL 写死 LIMIT。
    @Select("""
            SELECT t.*
            FROM pay_trade t
            WHERE t.trade_type = 'gateway'
              AND t.deleted=false
              AND NOT EXISTS (SELECT 1 FROM pay_close_retry r WHERE r.trade_no=t.trade_no AND r.deleted=false)
              AND t.status = 'processing'
              AND EXISTS (
                  SELECT 1 FROM pay_gateway_order o
                  WHERE o.id = t.container_id
                    AND o.deleted = false
                    AND o.expired_time < #{now}
              )
            ORDER BY t.create_time ASC
            """)
    IPage<PayTrade> findGatewayTimeoutTrades(IPage<PayTrade> page, @Param("now") OffsetDateTime now);
}
