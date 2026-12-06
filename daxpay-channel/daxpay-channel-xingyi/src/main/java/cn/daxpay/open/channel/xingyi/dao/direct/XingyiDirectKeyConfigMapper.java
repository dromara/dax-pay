package cn.daxpay.open.channel.xingyi.dao.direct;

import cn.daxpay.open.channel.xingyi.entity.direct.XingyiDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 星驿付直连密钥配置
@Mapper
public interface XingyiDirectKeyConfigMapper extends DaxJoinMapper<XingyiDirectKeyConfig> {
}
