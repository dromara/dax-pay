package cn.daxpay.open.channel.adapay.dao.direct;

import cn.daxpay.open.channel.adapay.entity.direct.AdapayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # Adapay 直连密钥配置 Manager
@Repository
public class AdapayDirectKeyConfigManager extends BaseManager<AdapayDirectKeyConfigMapper, AdapayDirectKeyConfig> {

    /// 根据通道商户号查询
    public Optional<AdapayDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(AdapayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询(只读, 配置完整性检查用, 无懒建副作用)
    public List<AdapayDirectKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(AdapayDirectKeyConfig::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 根据通道商户号删除
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(AdapayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(AdapayDirectKeyConfig::getApiKey, null)
                .set(AdapayDirectKeyConfig::getPrivateKey, null)
                .set(AdapayDirectKeyConfig::getPublicKey, null)
                .eq(AdapayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
