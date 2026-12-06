package cn.daxpay.open.channel.mock.dao.credential;

import cn.daxpay.open.channel.mock.entity.credential.MockGatewayCredential;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # Mock 模拟通道网关签名密钥配置
///
@Mapper
public interface MockChannelCredentialMapper extends DaxJoinMapper<MockGatewayCredential> {
}
