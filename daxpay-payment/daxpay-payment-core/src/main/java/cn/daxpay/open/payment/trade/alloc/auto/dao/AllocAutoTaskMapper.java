package cn.daxpay.open.payment.trade.alloc.auto.dao;

import cn.daxpay.open.payment.trade.alloc.auto.entity.AllocAutoTask;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 自动分账任务 Mapper
///
@Mapper
public interface AllocAutoTaskMapper extends DaxJoinMapper<AllocAutoTask> {
}
