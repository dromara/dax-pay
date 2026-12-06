package cn.daxpay.open.channel.llianpay.dao.direct;

import cn.daxpay.open.channel.llianpay.entity.direct.LlianpayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 连连支付直连密钥配置
@Mapper
public interface LlianpayDirectKeyConfigMapper extends DaxJoinMapper<LlianpayDirectKeyConfig> {
}
