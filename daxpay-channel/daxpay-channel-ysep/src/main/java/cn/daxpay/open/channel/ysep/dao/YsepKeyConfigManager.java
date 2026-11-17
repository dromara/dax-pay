package cn.daxpay.open.channel.ysep.dao;

import cn.daxpay.open.channel.ysep.entity.YsepKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 银盛通道密钥配置 Manager
@Repository
public class YsepKeyConfigManager extends BaseManager<YsepKeyConfigMapper, YsepKeyConfig> {

    /// 根据通道商户号查询(通道商户号全局唯一, 产品由行内 product 字段表达)
    public Optional<YsepKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(YsepKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询(只读, 配置完整性检查用, 无懒建副作用)
    public List<YsepKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(YsepKeyConfig::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 按通道商户号删除(通道商户删除时清理扩展数据)
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(YsepKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空证书/密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(YsepKeyConfig::getMerchantCertPfx, null)
                .set(YsepKeyConfig::getMerchantCertPassword, null)
                .set(YsepKeyConfig::getYsepayPublicCert, null)
                .eq(YsepKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
