package cn.daxpay.open.channel.ums.dao.direct;

import cn.daxpay.open.channel.ums.entity.direct.UmsDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 银联商务直连密钥配置
@Repository
public class UmsDirectKeyConfigManager extends BaseManager<UmsDirectKeyConfigMapper, UmsDirectKeyConfig> {

    /// 根据通道商户号查询
    public Optional<UmsDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(UmsDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号和沙箱标志查询(双环境并存)
    public Optional<UmsDirectKeyConfig> findByChannelMchNoAndSandbox(String channelMchNo, boolean sandbox) {
        return lambdaQuery()
                .eq(UmsDirectKeyConfig::getChannelMchNo, channelMchNo)
                .eq(UmsDirectKeyConfig::getSandbox, sandbox)
                .oneOpt();
    }

    /// 根据通道商户号集合和沙箱标志批量查询(双环境并存, 只读, 配置完整性检查用, 无懒建副作用)
    public List<UmsDirectKeyConfig> listByChannelMchNosAndSandbox(Collection<String> channelMchNos, boolean sandbox) {
        return lambdaQuery()
                .in(UmsDirectKeyConfig::getChannelMchNo, channelMchNos)
                .eq(UmsDirectKeyConfig::getSandbox, sandbox)
                .list();
    }

    /// 根据通道商户号删除
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(UmsDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(UmsDirectKeyConfig::getAppKey, null)
                .set(UmsDirectKeyConfig::getSecretKey, null)
                .eq(UmsDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
