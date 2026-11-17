package cn.daxpay.open.channel.helipay.dao;

import cn.daxpay.open.channel.helipay.entity.HelipayKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 合利宝通道密钥配置
@Repository
public class HelipayKeyConfigManager extends BaseManager<HelipayKeyConfigMapper, HelipayKeyConfig> {

    /// 根据通道商户号查询
    public Optional<HelipayKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(HelipayKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询(只读, 配置完整性检查用, 无懒建副作用)
    public List<HelipayKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(HelipayKeyConfig::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(HelipayKeyConfig::getSignKey, null)
                .eq(HelipayKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
