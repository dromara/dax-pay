package cn.daxpay.open.channel.douyin.dao.direct;

import cn.daxpay.open.channel.douyin.entity.direct.DouyinTransferConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 抖音转账配置
///
/// 抖音转账配置 MyBatis-Plus Mapper, 继承 DaxJoinMapper 支持多表联查。
///
@Mapper
public interface DouyinTransferConfigMapper extends DaxJoinMapper<DouyinTransferConfig> {
}
