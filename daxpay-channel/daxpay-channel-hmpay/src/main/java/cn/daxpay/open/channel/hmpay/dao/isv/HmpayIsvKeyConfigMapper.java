package cn.daxpay.open.channel.hmpay.dao.isv;

import cn.daxpay.open.channel.hmpay.entity.isv.HmpayIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 河马付服务商密钥配置 Mapper
@Mapper
public interface HmpayIsvKeyConfigMapper extends DaxJoinMapper<HmpayIsvKeyConfig> {
}
