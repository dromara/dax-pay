package cn.daxpay.open.payment.douyin.dao.platform;

import cn.daxpay.open.payment.douyin.entity.platform.DyPlatformAppCapability;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 平台抖音应用默认能力绑定
///
@Mapper
public interface DyPlatformAppCapabilityMapper extends DaxJoinMapper<DyPlatformAppCapability> {
}
