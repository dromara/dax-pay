package cn.daxpay.open.plugin.risk.dao;

import cn.daxpay.open.plugin.risk.entity.PayBlacklist;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 黑名单 Mapper
///
@Mapper
public interface PayBlacklistMapper extends DaxJoinMapper<PayBlacklist> {
}
