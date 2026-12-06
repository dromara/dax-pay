package cn.daxpay.open.channel.fuyou.dao.direct;

import cn.daxpay.open.channel.fuyou.entity.direct.FuyouDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 富友直连商户密钥配置 Mapper
@Mapper
public interface FuyouDirectKeyConfigMapper extends DaxJoinMapper<FuyouDirectKeyConfig> {
}
