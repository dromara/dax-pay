package cn.daxpay.open.channel.alipay.dao.direct;

import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付宝直连商户应用
///
/// 支付宝直连商户应用 MyBatis-Plus Mapper，继承 DaxJoinMapper 支持多表联查。
///
@Mapper
public interface AlipayDirectAppMapper extends DaxJoinMapper<AlipayDirectApp> {
}
