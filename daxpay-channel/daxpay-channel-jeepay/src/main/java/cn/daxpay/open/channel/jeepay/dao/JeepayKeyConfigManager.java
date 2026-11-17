package cn.daxpay.open.channel.jeepay.dao;

import cn.daxpay.open.channel.jeepay.entity.JeepayKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # Jeepay通道密钥配置
@Repository
public class JeepayKeyConfigManager extends BaseManager<JeepayKeyConfigMapper, JeepayKeyConfig> {

    /// 根据通道商户号查询
    public Optional<JeepayKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(JeepayKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询(只读, 配置完整性检查用, 无懒建副作用)
    public List<JeepayKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(JeepayKeyConfig::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(JeepayKeyConfig::getAppSecret, null)
                .eq(JeepayKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
