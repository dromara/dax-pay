package cn.daxpay.open.payment.merchant.dao.wxverify;

import cn.daxpay.open.payment.merchant.entity.wxverify.WxDomainVerify;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 微信域名验证文件
///
@Mapper
public interface WxDomainVerifyMapper extends DaxJoinMapper<WxDomainVerify> {
}
