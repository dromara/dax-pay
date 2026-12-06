package cn.daxpay.open.channel.alipay.dao.isv;

import cn.daxpay.open.channel.alipay.entity.isv.AlipayIsvApp;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付宝服务商应用
///
/// 支付宝服务商应用 MyBatis-Plus Mapper，继承 DaxJoinMapper 支持多表联查。
///
@Mapper
public interface AlipayIsvAppMapper extends DaxJoinMapper<AlipayIsvApp> {
}
