package cn.daxpay.open.channel.ums.dao.direct;

import cn.daxpay.open.channel.ums.entity.direct.UmsDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 银联商务直连密钥配置
@Mapper
public interface UmsDirectKeyConfigMapper extends DaxJoinMapper<UmsDirectKeyConfig> {
}
