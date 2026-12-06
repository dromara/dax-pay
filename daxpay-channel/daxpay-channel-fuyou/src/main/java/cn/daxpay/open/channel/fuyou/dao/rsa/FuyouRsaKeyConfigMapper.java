package cn.daxpay.open.channel.fuyou.dao.rsa;

import cn.daxpay.open.channel.fuyou.entity.rsa.FuyouRsaKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 富友 RSA 密钥对配置 Mapper
@Mapper
public interface FuyouRsaKeyConfigMapper extends DaxJoinMapper<FuyouRsaKeyConfig> {
}
