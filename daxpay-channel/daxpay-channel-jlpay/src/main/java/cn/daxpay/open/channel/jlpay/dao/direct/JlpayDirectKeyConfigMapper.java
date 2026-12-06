package cn.daxpay.open.channel.jlpay.dao.direct;

import cn.daxpay.open.channel.jlpay.entity.direct.JlpayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 嘉联直连密钥配置
@Mapper
public interface JlpayDirectKeyConfigMapper extends DaxJoinMapper<JlpayDirectKeyConfig> {
}
