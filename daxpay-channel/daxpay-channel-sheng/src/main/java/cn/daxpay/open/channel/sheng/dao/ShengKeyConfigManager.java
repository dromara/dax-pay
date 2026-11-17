package cn.daxpay.open.channel.sheng.dao;

import cn.daxpay.open.channel.sheng.entity.ShengKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 盛付通通道密钥配置
@Repository
public class ShengKeyConfigManager extends BaseManager<ShengKeyConfigMapper, ShengKeyConfig> {

    /// 根据通道商户号查询
    public Optional<ShengKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(ShengKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询(只读, 配置完整性检查用, 无懒建副作用)
    public List<ShengKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(ShengKeyConfig::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(ShengKeyConfig::getMerchantPrivateKey, null)
                .set(ShengKeyConfig::getShengpayPublicKey, null)
                .eq(ShengKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
