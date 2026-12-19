package cn.daxpay.open.payment.trade.runtime.service.close;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.OffsetDateTime;

@Mapper
public interface CloseRetryMapper extends BaseMapper<CloseRetry> {
    record History(OffsetDateTime firstFailure, OffsetDateTime lastFailure) {}

    @Select("""
            SELECT min(create_time) AS "firstFailure", max(create_time) AS "lastFailure"
            FROM pay_close_record
            WHERE trade_no=#{tradeNo} AND mch_no=#{mchNo} AND deleted=false AND closed=false AND close_type='timeout'
            """)
    History history(@Param("tradeNo") String tradeNo, @Param("mchNo") String mchNo);

    @Update("""
            UPDATE pay_close_retry
            SET retry_stage=#{nextStage}, status=#{status}, next_retry_time=#{nextTime}, version=version+1,
                last_modified_time=now()
            WHERE id=#{row.id} AND mch_no=#{row.mchNo} AND version=#{row.version}
              AND status='waiting' AND deleted=false
            """)
    int claim(@Param("row") CloseRetry row, @Param("nextStage") int nextStage,
              @Param("status") String status, @Param("nextTime") OffsetDateTime nextTime);
}
