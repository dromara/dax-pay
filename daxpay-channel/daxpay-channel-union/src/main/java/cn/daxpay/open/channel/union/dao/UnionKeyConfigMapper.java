package cn.daxpay.open.channel.union.dao;

import cn.daxpay.open.channel.union.entity.UnionKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 云闪付密钥配置
@Mapper
public interface UnionKeyConfigMapper extends DaxJoinMapper<UnionKeyConfig> {
}
