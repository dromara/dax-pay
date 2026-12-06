package cn.daxpay.open.channel.cpcn.dao.direct;

import cn.daxpay.open.channel.cpcn.entity.direct.CpcnDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 中金直连密钥配置
@Mapper
public interface CpcnDirectKeyConfigMapper extends DaxJoinMapper<CpcnDirectKeyConfig> {
}
