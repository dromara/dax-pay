package cn.daxpay.open.payment.trade.alloc.group.dao;

import cn.daxpay.open.payment.trade.alloc.param.AllocReceiverLedgerQuery;
import cn.daxpay.open.payment.trade.alloc.result.AllocReceiverLedgerResult;
import cn.daxpay.open.platform.common.mybatisplus.handler.encrypt.DataEncryptTypeHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

/// 分账接收方只读台账。数据库合并分页，只解密当前页；产品范围取已装配的档案门面。
@Mapper
public interface AllocReceiverLedgerMapper {

    @Results({
            @Result(column = "receiver_account", property = "receiverAccount", typeHandler = DataEncryptTypeHandler.class),
            @Result(column = "receiver_name", property = "receiverName", typeHandler = DataEncryptTypeHandler.class)
    })
    @Select("""
            <script>
            SELECT r.id, r.mch_no, m.mch_name, r.channel_mch_no, c.channel_merchant_name,
                   c.product, r.receiver_type, r.receiver_account, r.receiver_name, r.alias, r.status
            FROM (
                SELECT id, mch_no, channel_mch_no, receiver_type, receiver_account, receiver_name, alias, status,
                       'alipay' AS archive_product
                FROM alipay_direct_alloc_receiver WHERE deleted = false
                UNION ALL
                SELECT id, mch_no, channel_mch_no, receiver_type, receiver_account, receiver_name, alias, status,
                       'alipay_isv' AS archive_product
                FROM alipay_isv_alloc_receiver WHERE deleted = false
                UNION ALL
                SELECT id, mch_no, channel_mch_no, receiver_type, receiver_account, receiver_name, alias, status,
                       'wechat_pay' AS archive_product
                FROM wechat_direct_alloc_receiver WHERE deleted = false
                UNION ALL
                SELECT id, mch_no, channel_mch_no, receiver_type, receiver_account, receiver_name, alias, status,
                       'wechat_isv' AS archive_product
                FROM wechat_isv_alloc_receiver WHERE deleted = false
                UNION ALL
                SELECT id, mch_no, channel_mch_no, receiver_type, receiver_account, receiver_name, alias, status,
                       'douyin_pay' AS archive_product
                FROM douyin_direct_alloc_receiver WHERE deleted = false
                UNION ALL
                SELECT id, mch_no, channel_mch_no, receiver_type, receiver_account, receiver_name, alias, status,
                       'mock' AS archive_product
                FROM mock_alloc_receiver WHERE deleted = false
            ) r
            JOIN mch_channel_merchant c ON c.channel_mch_no = r.channel_mch_no AND c.mch_no = r.mch_no
                AND c.deleted = false AND (c.product = r.archive_product
                    OR (r.archive_product = 'mock' AND c.product IN ('mock_pay', 'mock_isv')))
            LEFT JOIN mch_info m ON m.mch_no = r.mch_no AND m.deleted = false
            WHERE c.product IN
            <foreach collection="products" item="p" open="(" separator="," close=")">#{p}</foreach>
            <if test="q.mchNo != null and q.mchNo != ''">AND r.mch_no = #{q.mchNo}</if>
            <if test="q.product != null and q.product != ''">AND c.product = #{q.product}</if>
            <if test="q.channelMchNo != null and q.channelMchNo != ''">AND r.channel_mch_no = #{q.channelMchNo}</if>
            <if test="q.status != null and q.status != ''">AND r.status = #{q.status}</if>
            ORDER BY r.id DESC, c.product
            </script>
            """)
    Page<AllocReceiverLedgerResult> page(Page<AllocReceiverLedgerResult> page,
                                          @Param("q") AllocReceiverLedgerQuery query,
                                          @Param("products") java.util.List<String> products);
}
