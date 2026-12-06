package cn.daxpay.open.channel.douyin.dao.direct;

import cn.daxpay.open.channel.douyin.entity.direct.DouyinDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 抖音直连密钥配置
///
@Mapper
public interface DouyinDirectKeyConfigMapper extends DaxJoinMapper<DouyinDirectKeyConfig> {
}
