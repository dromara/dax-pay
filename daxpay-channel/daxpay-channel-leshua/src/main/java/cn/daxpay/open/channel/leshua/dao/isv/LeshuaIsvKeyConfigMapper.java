package cn.daxpay.open.channel.leshua.dao.isv;

import cn.daxpay.open.channel.leshua.entity.isv.LeshuaIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 乐刷服务商密钥配置
///
@Mapper
public interface LeshuaIsvKeyConfigMapper extends DaxJoinMapper<LeshuaIsvKeyConfig> {
}
