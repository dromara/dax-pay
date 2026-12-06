package cn.daxpay.open.payment.trade.notice.dao;

import cn.daxpay.open.payment.trade.notice.entity.MchNoticeTask;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户出站通知任务 Mapper
///
@Mapper
public interface MchNoticeTaskMapper extends DaxJoinMapper<MchNoticeTask> {
}
