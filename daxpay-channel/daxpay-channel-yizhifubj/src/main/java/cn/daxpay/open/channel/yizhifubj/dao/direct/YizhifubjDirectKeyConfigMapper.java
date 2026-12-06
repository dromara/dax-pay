package cn.daxpay.open.channel.yizhifubj.dao.direct;

import cn.daxpay.open.channel.yizhifubj.entity.direct.YizhifubjDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 一直付直连密钥配置
@Mapper
public interface YizhifubjDirectKeyConfigMapper extends DaxJoinMapper<YizhifubjDirectKeyConfig> {
}
