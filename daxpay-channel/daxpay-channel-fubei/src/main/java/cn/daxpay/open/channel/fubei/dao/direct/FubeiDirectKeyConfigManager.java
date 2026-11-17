package cn.daxpay.open.channel.fubei.dao.direct;

import cn.daxpay.open.channel.fubei.entity.direct.FubeiDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 付呗直连密钥配置
@Repository
public class FubeiDirectKeyConfigManager extends BaseManager<FubeiDirectKeyConfigMapper, FubeiDirectKeyConfig> {

    /// 根据通道商户号查询
    public Optional<FubeiDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(FubeiDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号和沙箱标志查询(双环境并存)
    public Optional<FubeiDirectKeyConfig> findByChannelMchNoAndSandbox(String channelMchNo, boolean sandbox) {
        return lambdaQuery()
                .eq(FubeiDirectKeyConfig::getChannelMchNo, channelMchNo)
                .eq(FubeiDirectKeyConfig::getSandbox, sandbox)
                .oneOpt();
    }

    /// 根据通道商户号集合和沙箱标志批量查询(双环境并存, 只读, 配置完整性检查用)
    public List<FubeiDirectKeyConfig> listByChannelMchNos(Collection<String> channelMchNos, boolean sandbox) {
        return lambdaQuery()
                .in(FubeiDirectKeyConfig::getChannelMchNo, channelMchNos)
                .eq(FubeiDirectKeyConfig::getSandbox, sandbox)
                .list();
    }

    /// 根据通道商户号删除
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(FubeiDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(FubeiDirectKeyConfig::getAppSecret, null)
                .eq(FubeiDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
