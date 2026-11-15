package cn.daxpay.open.channel.lakala.dao.isv;

import cn.daxpay.open.channel.lakala.entity.isv.LakalaIsvKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 拉卡拉服务商密钥配置
///
@Slf4j
@Service
public class LakalaIsvKeyConfigManager extends BaseManager<LakalaIsvKeyConfigMapper, LakalaIsvKeyConfig> {

    /// 根据产品编码查询(平台为唯一服务商, 密钥全局唯一)
    public Optional<LakalaIsvKeyConfig> findByProduct(String product) {
        return lambdaQuery()
                .eq(LakalaIsvKeyConfig::getProduct, product)
                .oneOpt();
    }

    /// 根据产品编码和沙箱标志查询(双环境并存)
    public Optional<LakalaIsvKeyConfig> findByProductAndSandbox(String product, boolean sandbox) {
        return lambdaQuery()
                .eq(LakalaIsvKeyConfig::getProduct, product)
                .eq(LakalaIsvKeyConfig::getSandbox, sandbox)
                .oneOpt();
    }

    /// 根据产品编码集合和沙箱标志批量查询(双环境并存, 只读, 配置完整性检查用)
    public List<LakalaIsvKeyConfig> listByProducts(Collection<String> products, boolean sandbox) {
        return lambdaQuery()
                .in(LakalaIsvKeyConfig::getProduct, products)
                .eq(LakalaIsvKeyConfig::getSandbox, sandbox)
                .list();
    }
}
