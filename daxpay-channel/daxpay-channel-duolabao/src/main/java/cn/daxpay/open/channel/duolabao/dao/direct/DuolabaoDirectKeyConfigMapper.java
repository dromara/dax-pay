package cn.daxpay.open.channel.duolabao.dao.direct;

import cn.daxpay.open.channel.duolabao.entity.direct.DuolabaoDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 哆啦宝直连密钥配置
@Mapper
public interface DuolabaoDirectKeyConfigMapper extends DaxJoinMapper<DuolabaoDirectKeyConfig> {
}
