package cn.daxpay.open.channel.xingyi.dao.direct;

import cn.daxpay.open.channel.xingyi.entity.direct.XingyiDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 星驿付直连密钥配置
@Repository
public class XingyiDirectKeyConfigManager extends BaseManager<XingyiDirectKeyConfigMapper, XingyiDirectKeyConfig> {

    /// 根据通道商户号和沙箱标志查询(双环境并存)
    public Optional<XingyiDirectKeyConfig> findByChannelMchNoAndSandbox(String channelMchNo, boolean sandbox) {
        return lambdaQuery()
                .eq(XingyiDirectKeyConfig::getChannelMchNo, channelMchNo)
                .eq(XingyiDirectKeyConfig::getSandbox, sandbox)
                .oneOpt();
    }

    /// 根据通道商户号集合和沙箱标志批量查询(双环境并存, 只读, 配置完整性检查用, 无懒建副作用)
    public List<XingyiDirectKeyConfig> listByChannelMchNosAndSandbox(Collection<String> channelMchNos, boolean sandbox) {
        return lambdaQuery()
                .in(XingyiDirectKeyConfig::getChannelMchNo, channelMchNos)
                .eq(XingyiDirectKeyConfig::getSandbox, sandbox)
                .list();
    }

    /// 根据通道商户号删除(两环境记录一并清理)
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(XingyiDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(XingyiDirectKeyConfig::getMerchantPublicKey, null)
                .eq(XingyiDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
