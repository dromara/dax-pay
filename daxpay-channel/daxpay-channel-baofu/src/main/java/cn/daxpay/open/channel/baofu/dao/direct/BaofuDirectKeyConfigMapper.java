package cn.daxpay.open.channel.baofu.dao.direct;

import cn.daxpay.open.channel.baofu.entity.direct.BaofuDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 宝付直连密钥配置
@Mapper
public interface BaofuDirectKeyConfigMapper extends DaxJoinMapper<BaofuDirectKeyConfig> {
}
