package cn.daxpay.open.channel.umfpay.dao.direct;

import cn.daxpay.open.channel.umfpay.entity.direct.UmfpayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 联动优势直连密钥配置
@Mapper
public interface UmfpayDirectKeyConfigMapper extends DaxJoinMapper<UmfpayDirectKeyConfig> {
}
