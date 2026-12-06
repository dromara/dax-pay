package cn.daxpay.open.payment.route.dao.scene;

import cn.daxpay.open.payment.route.entity.scene.PayRouteSceneConfig;
import cn.daxpay.open.platform.common.mybatisplus.join.api.DaxJoinMapper;
import org.apache.ibatis.annotations.Mapper;

/// # 支付通道路由场景模式配置 Mapper
///
@Mapper
public interface PayRouteSceneConfigMapper extends DaxJoinMapper<PayRouteSceneConfig> {
}
