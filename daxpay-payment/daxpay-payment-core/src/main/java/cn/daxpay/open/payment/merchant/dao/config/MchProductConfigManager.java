package cn.daxpay.open.payment.merchant.dao.config;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.payment.merchant.entity.config.MchProductConfig;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// # 商户支付产品授权配置管理器
///
/// 本表不在 mch_no 租户隔离表集合内(见实体注释), 所有查询均带 mch_no 显式条件。
@Repository
public class MchProductConfigManager extends BaseManager<MchProductConfigMapper, MchProductConfig> {

    /// 查询商户全部显式配置
    public List<MchProductConfig> findAllByMchNo(String mchNo) {
        return lambdaQuery()
                .eq(MchProductConfig::getMchNo, mchNo)
                .list();
    }

    /// 查询商户指定通道下的显式配置
    public List<MchProductConfig> findAllByMchNoAndChannel(String mchNo, String channel) {
        return lambdaQuery()
                .eq(MchProductConfig::getMchNo, mchNo)
                .eq(MchProductConfig::getChannel, channel)
                .list();
    }

    /// 查询商户指定通道与产品的显式配置
    public Optional<MchProductConfig> findByMchNoAndChannelAndProduct(String mchNo, String channel, String product) {
        return lambdaQuery()
                .eq(MchProductConfig::getMchNo, mchNo)
                .eq(MchProductConfig::getChannel, channel)
                .eq(MchProductConfig::getProduct, product)
                .oneOpt();
    }

    /// 删除商户指定产品的显式配置(恢复默认放行)
    public void deleteByMchNoAndChannelAndProduct(String mchNo, String channel, String product) {
        lambdaUpdate()
                .eq(MchProductConfig::getMchNo, mchNo)
                .eq(MchProductConfig::getChannel, channel)
                .eq(MchProductConfig::getProduct, product)
                .remove();
    }
}
