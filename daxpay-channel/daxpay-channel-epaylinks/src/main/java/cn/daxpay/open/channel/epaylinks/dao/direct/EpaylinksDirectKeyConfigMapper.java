package cn.daxpay.open.channel.epaylinks.dao.direct;

import cn.daxpay.open.channel.epaylinks.entity.direct.EpaylinksDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 易票联直连密钥配置
@Mapper
public interface EpaylinksDirectKeyConfigMapper extends DaxJoinMapper<EpaylinksDirectKeyConfig> {
}
