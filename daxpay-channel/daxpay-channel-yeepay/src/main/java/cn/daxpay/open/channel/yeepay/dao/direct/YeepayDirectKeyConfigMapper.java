package cn.daxpay.open.channel.yeepay.dao.direct;

import cn.daxpay.open.channel.yeepay.entity.direct.YeepayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 易宝直连密钥配置
@Mapper
public interface YeepayDirectKeyConfigMapper extends DaxJoinMapper<YeepayDirectKeyConfig> {
}
