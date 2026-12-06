package cn.daxpay.open.plugin.easypay.dao;

import cn.daxpay.open.plugin.easypay.entity.EasyPayCredential;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 易支付凭证 Mapper
///
@Mapper
public interface EasyPayCredentialMapper extends DaxJoinMapper<EasyPayCredential> {
}
