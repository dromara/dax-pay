package cn.daxpay.open.channel.youzan.dao.direct;

import cn.daxpay.open.channel.youzan.entity.direct.YouzanDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 有赞直连密钥配置
@Mapper
public interface YouzanDirectKeyConfigMapper extends DaxJoinMapper<YouzanDirectKeyConfig> {
}
