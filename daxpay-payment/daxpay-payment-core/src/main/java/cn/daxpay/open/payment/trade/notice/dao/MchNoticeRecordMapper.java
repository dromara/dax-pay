package cn.daxpay.open.payment.trade.notice.dao;

import cn.daxpay.open.payment.trade.notice.entity.MchNoticeRecord;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户出站通知发送记录 Mapper
///
@Mapper
public interface MchNoticeRecordMapper extends DaxJoinMapper<MchNoticeRecord> {
}
