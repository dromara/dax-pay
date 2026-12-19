package cn.daxpay.open.payment.merchant.dao.channel;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/// 资金业务与注销共用的数据库校验。跨域 UNION、反查子查询及行共享锁无法由连表 wrapper 表达。
@Mapper
public interface UnsettledBusinessMapper {

    /// 创建交易的原事务持有配置共享锁，注销按同一行 FOR UPDATE 串行。
    /// 无通道的网关预单只锁商户和应用；历史交易缺少应用号时不猜测默认应用。
    @Select("""
            <script>
            SELECT true FROM mch_info m
            <if test="appId != null">
                JOIN mch_app_info a ON a.mch_no = m.mch_no AND a.app_id = #{appId} AND NOT a.deleted
            </if>
            <if test="channelMchNo != null">
                JOIN mch_channel_merchant c ON c.mch_no = m.mch_no
                     AND c.channel_mch_no = #{channelMchNo} AND NOT c.deleted
            </if>
            WHERE m.mch_no = #{mchNo} AND NOT m.deleted
            FOR SHARE
            </script>
            """)
    Boolean lockForCreation(@Param("mchNo") String mchNo, @Param("appId") String appId,
                            @Param("channelMchNo") String channelMchNo);

    /// 历史转账凭证的通道商户号取自对应容器，同时校验容器所属商户。
    /// 容器丢失时不能据此放行注销。尚未选路的网关预单仅阻止删除商户或应用。
    @Select("""
            <script>
            SELECT EXISTS (
                SELECT 1 FROM (
                    SELECT mch_no, app_id, channel_mch_no FROM pay_trade
                    WHERE NOT deleted AND status IN ('init', 'processing')
                    UNION ALL
                    SELECT mch_no, app_id, channel_mch_no FROM pay_gateway_order g
                    WHERE NOT deleted AND status IN ('wait_pay', 'paying')
                      AND NOT EXISTS (SELECT 1 FROM pay_trade t WHERE t.container_id = g.id
                                      AND t.trade_type = 'gateway' AND NOT t.deleted)
                    UNION ALL
                    SELECT mch_no, app_id, channel_mch_no FROM pay_refund_order
                    WHERE NOT deleted AND status = 'progress'
                    UNION ALL
                    SELECT mch_no, app_id, channel_mch_no FROM pay_alloc_order
                    WHERE NOT deleted AND status = 'processing'
                    UNION ALL
                    SELECT mch_no, app_id, channel_mch_no FROM pay_abnormal_order
                    WHERE NOT deleted AND handle_status = 'pending'
                    UNION ALL
                    SELECT t.mch_no, coalesce(nullif(t.app_id, ''), o.app_id), coalesce(o.channel_mch_no, '')
                    FROM pay_transfer_trade t
                    LEFT JOIN (
                        SELECT 'wechat' kind, id, mch_no, app_id, channel_mch_no
                        FROM pay_transfer_order_wechat WHERE NOT deleted
                        UNION ALL
                        SELECT 'alipay', id, mch_no, app_id, channel_mch_no
                        FROM pay_transfer_order_alipay WHERE NOT deleted
                        UNION ALL
                        SELECT 'douyin', id, mch_no, app_id, channel_mch_no
                        FROM pay_transfer_order_douyin WHERE NOT deleted
                    ) o ON o.kind = t.container_channel AND o.id = t.container_id AND o.mch_no = t.mch_no
                    WHERE NOT t.deleted AND t.status IN ('init','processing')
                ) pending
                WHERE mch_no = #{mchNo}
                <if test="appId != null">
                    AND (app_id = #{appId} OR nullif(trim(app_id), '') IS NULL)
                </if>
                <if test="channelMchNo != null">
                    AND (channel_mch_no = #{channelMchNo} OR channel_mch_no = '')
                </if>
            )
            </script>
            """)
    boolean existsPending(@Param("mchNo") String mchNo, @Param("appId") String appId,
                          @Param("channelMchNo") String channelMchNo);
}
