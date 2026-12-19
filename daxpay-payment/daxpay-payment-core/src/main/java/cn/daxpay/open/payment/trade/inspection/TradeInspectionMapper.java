package cn.daxpay.open.payment.trade.inspection;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/// 一条语句使用同一快照。只读取密钥配置的归属列。
/// 流水仅核对近七天创建的成功单，避免将流水功能启用前的历史交易认作漏账。
@Mapper
public interface TradeInspectionMapper {

    record Finding(String category, long total) {}

    @Options(timeout = 90, useCache = false)
    @Select("""
            WITH transfers AS (
                SELECT 'wechat' AS kind, id, mch_no, app_id, channel_mch_no, transfer_no, biz_transfer_no, amount, currency, status
                FROM pay_transfer_order_wechat WHERE NOT deleted
                UNION ALL
                SELECT 'alipay', id, mch_no, app_id, channel_mch_no, transfer_no, biz_transfer_no, amount, currency, status
                FROM pay_transfer_order_alipay WHERE NOT deleted
                UNION ALL
                SELECT 'douyin', id, mch_no, app_id, channel_mch_no, transfer_no, biz_transfer_no, amount, currency, status
                FROM pay_transfer_order_douyin WHERE NOT deleted
            ), pending AS (
                SELECT mch_no, app_id, channel_mch_no, create_time, true AS routed
                FROM pay_trade WHERE NOT deleted AND status IN ('init','processing')
                UNION ALL
                SELECT mch_no, app_id, channel_mch_no, create_time, channel_mch_no IS NOT NULL
                FROM pay_gateway_order g WHERE NOT deleted AND status IN ('wait_pay','paying')
                  AND NOT EXISTS (SELECT 1 FROM pay_trade t WHERE NOT t.deleted AND t.trade_type='gateway' AND t.container_id=g.id)
                UNION ALL
                SELECT mch_no, app_id, channel_mch_no, create_time, true FROM pay_refund_order WHERE NOT deleted AND status='progress'
                UNION ALL
                SELECT mch_no, app_id, channel_mch_no, create_time, true FROM pay_alloc_order WHERE NOT deleted AND status='processing'
                UNION ALL
                SELECT t.mch_no, t.app_id, o.channel_mch_no, t.create_time, true
                FROM pay_transfer_trade t LEFT JOIN transfers o ON o.kind=t.container_channel AND o.id=t.container_id
                WHERE NOT t.deleted AND t.status IN ('init','processing')
            ), credentials AS (
                SELECT mch_no, channel_mch_no FROM adapay_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM alipay_direct_app_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM baofu_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM cpcn_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM douyin_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM duolabao_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM easy_pay_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM epaylinks_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM fubei_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM fuyou_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM fuyou_rsa_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM helipay_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM jee_pay_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM jlpay_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM kuaiqian_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM llianpay_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM long_pay_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM sand_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM sheng_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM shouqianba_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM stripe_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM umfpay_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM ums_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM union_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM wechat_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM xingyi_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM yeepay_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM yisheng_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM yizhifubj_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM youzan_direct_key_config WHERE NOT deleted
                UNION ALL SELECT mch_no, channel_mch_no FROM ysep_key_config WHERE NOT deleted
            )
            SELECT 'pendingOwner' AS category, count(*) AS total FROM pending p
            WHERE NOT EXISTS (SELECT 1 FROM mch_info m WHERE NOT m.deleted AND m.mch_no=p.mch_no)
               OR NOT EXISTS (SELECT 1 FROM mch_app_info a WHERE NOT a.deleted AND a.mch_no=p.mch_no AND a.app_id=p.app_id)
               OR (p.routed AND NOT EXISTS (SELECT 1 FROM mch_channel_merchant c WHERE NOT c.deleted
                                           AND c.mch_no=p.mch_no AND c.channel_mch_no=p.channel_mch_no))
            UNION ALL
            SELECT 'pendingOver7Days', count(*) FROM pending WHERE create_time IS NULL OR create_time < now() - interval '7 days'
            UNION ALL
            SELECT 'pendingAbnormal', count(*) FROM pay_abnormal_order WHERE NOT deleted AND handle_status='pending'
            UNION ALL
            SELECT 'paymentTime', count(*) FROM pay_trade WHERE NOT deleted AND status='success' AND pay_time IS NULL
            UNION ALL
            SELECT 'refundTime', count(*) FROM pay_refund_order WHERE NOT deleted AND status='success' AND finish_time IS NULL
            UNION ALL
            SELECT 'transferApp', count(*) FROM pay_transfer_trade WHERE NOT deleted AND nullif(trim(app_id),'') IS NULL
            UNION ALL
            SELECT 'transferMismatch', count(*)
            FROM (SELECT * FROM pay_transfer_trade WHERE NOT deleted) t
            FULL JOIN transfers o ON o.kind=t.container_channel AND o.id=t.container_id
            WHERE t.id IS NULL OR o.id IS NULL
               OR (t.mch_no,t.app_id,t.trade_no,t.biz_transfer_no,t.amount,t.currency,t.status)
                  IS DISTINCT FROM (o.mch_no,o.app_id,o.transfer_no,o.biz_transfer_no,o.amount,o.currency,o.status)
            UNION ALL
            SELECT 'paymentContainer', count(*) FROM pay_trade t
            LEFT JOIN (
                SELECT 'normal' AS kind, id, mch_no, app_id, channel_mch_no, amount, currency FROM pay_normal_order WHERE NOT deleted
                UNION ALL
                SELECT 'gateway', id, mch_no, app_id, channel_mch_no, amount, currency FROM pay_gateway_order WHERE NOT deleted
            ) o ON o.kind=t.trade_type AND o.id=t.container_id
            WHERE NOT t.deleted AND t.trade_type IN ('normal','gateway')
              AND (o.id IS NULL OR (t.mch_no,t.app_id,t.channel_mch_no,t.amount,t.currency)
                   IS DISTINCT FROM (o.mch_no,o.app_id,o.channel_mch_no,o.amount,o.currency))
            UNION ALL
            SELECT 'refundMismatch', count(*) FROM pay_refund_order r
            LEFT JOIN pay_trade t ON NOT t.deleted AND t.trade_no=r.trade_no
            WHERE NOT r.deleted AND (t.id IS NULL OR (r.mch_no,r.app_id,r.currency) IS DISTINCT FROM (t.mch_no,t.app_id,t.currency)
                                     OR r.amount <= 0 OR r.amount > t.amount)
            UNION ALL
            SELECT 'recentPayFlow', count(*) FROM pay_trade t
            LEFT JOIN pay_fund_flow f ON NOT f.deleted AND f.flow_type='pay' AND f.trade_no=t.trade_no
            WHERE NOT t.deleted AND t.status='success' AND t.create_time >= now() - interval '7 days'
              AND (f.id IS NULL OR (t.mch_no,t.app_id,coalesce(t.posted_amount,t.amount),t.currency)
                   IS DISTINCT FROM (f.mch_no,f.app_id,f.amount,f.currency))
            UNION ALL
            SELECT 'recentRefundFlow', count(*) FROM pay_refund_order r
            LEFT JOIN pay_fund_flow f ON NOT f.deleted AND f.flow_type='refund' AND f.refund_no=r.refund_no
            WHERE NOT r.deleted AND r.status='success' AND r.create_time >= now() - interval '7 days'
              AND (f.id IS NULL OR (r.mch_no,r.app_id,r.trade_no,r.amount,r.currency)
                   IS DISTINCT FROM (f.mch_no,f.app_id,f.trade_no,f.amount,f.currency))
            UNION ALL
            SELECT 'orphanKey', count(*) FROM credentials k
            WHERE NOT EXISTS (SELECT 1 FROM mch_channel_merchant c WHERE NOT c.deleted
                              AND c.mch_no=k.mch_no AND c.channel_mch_no=k.channel_mch_no)
            UNION ALL
            SELECT 'duplicateDefault', count(*) FROM (
                SELECT 1 FROM mch_app_info WHERE NOT deleted AND default_app GROUP BY mch_no HAVING count(*)>1
                UNION ALL
                SELECT 1 FROM mch_store_info WHERE NOT deleted AND default_store GROUP BY mch_no HAVING count(*)>1
                UNION ALL
                SELECT 1 FROM base_user_protocol WHERE NOT deleted AND default_protocol GROUP BY type,client_type HAVING count(*)>1
            ) duplicates
            """)
    List<Finding> inspect();
}
