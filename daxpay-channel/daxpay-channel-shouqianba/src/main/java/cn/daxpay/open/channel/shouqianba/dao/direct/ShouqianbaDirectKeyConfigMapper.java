package cn.daxpay.open.channel.shouqianba.dao.direct;

import cn.daxpay.open.channel.shouqianba.entity.direct.ShouqianbaDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 收钱吧直连密钥配置
@Mapper
public interface ShouqianbaDirectKeyConfigMapper extends DaxJoinMapper<ShouqianbaDirectKeyConfig> {
}
