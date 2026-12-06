package cn.daxpay.open.channel.hkrt.dao.isv;

import cn.daxpay.open.channel.hkrt.entity.isv.HkrtIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 海科融通服务商密钥配置
///
@Mapper
public interface HkrtIsvKeyConfigMapper extends DaxJoinMapper<HkrtIsvKeyConfig> {
}
