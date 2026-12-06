package cn.daxpay.open.channel.sand.dao.direct;

import cn.daxpay.open.channel.sand.entity.direct.SandDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 杉德直连密钥配置
@Mapper
public interface SandDirectKeyConfigMapper extends DaxJoinMapper<SandDirectKeyConfig> {
}
