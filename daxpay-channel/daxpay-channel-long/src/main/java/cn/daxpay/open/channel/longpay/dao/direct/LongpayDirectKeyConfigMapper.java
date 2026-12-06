package cn.daxpay.open.channel.longpay.dao.direct;

import cn.daxpay.open.channel.longpay.entity.direct.LongpayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 建行龙支付直连密钥配置
@Mapper
public interface LongpayDirectKeyConfigMapper extends DaxJoinMapper<LongpayDirectKeyConfig> {
}
