package cn.daxpay.open.channel.kuaiqian.dao.direct;

import cn.daxpay.open.channel.kuaiqian.entity.direct.KuaiqianDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 快钱直连密钥配置
@Mapper
public interface KuaiqianDirectKeyConfigMapper extends DaxJoinMapper<KuaiqianDirectKeyConfig> {
}
