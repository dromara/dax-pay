package cn.daxpay.open.channel.fubei.dao.direct;

import cn.daxpay.open.channel.fubei.entity.direct.FubeiDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 付呗直连密钥配置
@Mapper
public interface FubeiDirectKeyConfigMapper extends DaxJoinMapper<FubeiDirectKeyConfig> {
}
