package cn.daxpay.open.channel.mock.dao.credential;

import cn.daxpay.open.channel.mock.entity.credential.MockPayCredential;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # Mock 模拟通道直连商户接入密钥
///
@Mapper
public interface MockDirectCredentialMapper extends DaxJoinMapper<MockPayCredential> {
}
