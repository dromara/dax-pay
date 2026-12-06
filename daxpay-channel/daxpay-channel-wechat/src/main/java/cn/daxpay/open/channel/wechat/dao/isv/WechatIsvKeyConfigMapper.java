package cn.daxpay.open.channel.wechat.dao.isv;

import cn.daxpay.open.channel.wechat.entity.isv.WechatIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 微信服务商密钥配置
///
@Mapper
public interface WechatIsvKeyConfigMapper extends DaxJoinMapper<WechatIsvKeyConfig> {
}
