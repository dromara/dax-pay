package cn.daxpay.open.channel.shouqianba.dao.direct;

import cn.daxpay.open.channel.shouqianba.entity.direct.ShouqianbaDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 收钱吧直连密钥配置
@Repository
public class ShouqianbaDirectKeyConfigManager extends BaseManager<ShouqianbaDirectKeyConfigMapper, ShouqianbaDirectKeyConfig> {

    /// 根据通道商户号查询
    public Optional<ShouqianbaDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(ShouqianbaDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号和沙箱标志查询(双环境并存)
    public Optional<ShouqianbaDirectKeyConfig> findByChannelMchNoAndSandbox(String channelMchNo, boolean sandbox) {
        return lambdaQuery()
                .eq(ShouqianbaDirectKeyConfig::getChannelMchNo, channelMchNo)
                .eq(ShouqianbaDirectKeyConfig::getSandbox, sandbox)
                .oneOpt();
    }

    /// 根据通道商户号集合和沙箱标志批量查询(双环境并存, 只读, 配置完整性检查用, 无懒建副作用)
    public List<ShouqianbaDirectKeyConfig> listByChannelMchNosAndSandbox(Collection<String> channelMchNos, boolean sandbox) {
        return lambdaQuery()
                .in(ShouqianbaDirectKeyConfig::getChannelMchNo, channelMchNos)
                .eq(ShouqianbaDirectKeyConfig::getSandbox, sandbox)
                .list();
    }

    /// 根据通道商户号删除
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(ShouqianbaDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(ShouqianbaDirectKeyConfig::getTerminalKey, null)
                .eq(ShouqianbaDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
