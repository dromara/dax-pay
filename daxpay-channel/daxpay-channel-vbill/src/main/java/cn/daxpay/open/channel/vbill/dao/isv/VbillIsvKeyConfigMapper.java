package cn.daxpay.open.channel.vbill.dao.isv;

import cn.daxpay.open.channel.vbill.entity.isv.VbillIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 随行付服务商密钥配置 Mapper
@Mapper
public interface VbillIsvKeyConfigMapper extends DaxJoinMapper<VbillIsvKeyConfig> {
}
