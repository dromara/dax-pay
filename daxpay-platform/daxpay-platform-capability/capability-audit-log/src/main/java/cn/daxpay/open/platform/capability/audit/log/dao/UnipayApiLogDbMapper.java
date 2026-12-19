package cn.daxpay.open.platform.capability.audit.log.dao;

import cn.daxpay.open.platform.capability.audit.log.entity.UnipayApiLogDb;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;

/// # 统一支付接口审计日志 Mapper
///
@Mapper
public interface UnipayApiLogDbMapper extends DaxJoinMapper<UnipayApiLogDb> {

    @Delete("""
            DELETE FROM starter_audit_unipay_log WHERE id IN (
                SELECT id FROM starter_audit_unipay_log WHERE operate_time <= #{offset} LIMIT #{batchSize}
            )
            """)
    int deleteByOperateTimeBefore(@Param("offset") OffsetDateTime offset, @Param("batchSize") int batchSize);
}
