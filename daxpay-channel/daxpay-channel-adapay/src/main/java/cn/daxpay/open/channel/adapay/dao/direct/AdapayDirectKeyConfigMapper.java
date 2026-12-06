package cn.daxpay.open.channel.adapay.dao.direct;

import cn.daxpay.open.channel.adapay.entity.direct.AdapayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # Adapay 直连密钥配置 Mapper
@Mapper
public interface AdapayDirectKeyConfigMapper extends DaxJoinMapper<AdapayDirectKeyConfig> {
}
