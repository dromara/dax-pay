package cn.daxpay.open.channel.yisheng.dao.direct;

import cn.daxpay.open.channel.yisheng.entity.direct.YishengDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 易生直连密钥配置
@Mapper
public interface YishengDirectKeyConfigMapper extends DaxJoinMapper<YishengDirectKeyConfig> {
}
