package cn.daxpay.open.payment.douyin.dao.merchant;

import cn.daxpay.open.payment.douyin.entity.merchant.DyMchApp;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 商户抖音应用
///
@Mapper
public interface DyMchAppMapper extends DaxJoinMapper<DyMchApp> {
}
