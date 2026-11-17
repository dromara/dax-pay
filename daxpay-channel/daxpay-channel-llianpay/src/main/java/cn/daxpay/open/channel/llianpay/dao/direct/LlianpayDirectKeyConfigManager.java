package cn.daxpay.open.channel.llianpay.dao.direct;

import cn.daxpay.open.channel.llianpay.entity.direct.LlianpayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 连连支付直连密钥配置
@Repository
public class LlianpayDirectKeyConfigManager extends BaseManager<LlianpayDirectKeyConfigMapper, LlianpayDirectKeyConfig> {

    /// 根据通道商户号查询
    public Optional<LlianpayDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(LlianpayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号和沙箱标志查询(双环境并存)
    public Optional<LlianpayDirectKeyConfig> findByChannelMchNoAndSandbox(String channelMchNo, boolean sandbox) {
        return lambdaQuery()
                .eq(LlianpayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .eq(LlianpayDirectKeyConfig::getSandbox, sandbox)
                .oneOpt();
    }

    /// 根据通道商户号集合和沙箱标志批量查询(双环境并存, 只读, 配置完整性检查用, 无懒建副作用)
    public List<LlianpayDirectKeyConfig> listByChannelMchNosAndSandbox(Collection<String> channelMchNos, boolean sandbox) {
        return lambdaQuery()
                .in(LlianpayDirectKeyConfig::getChannelMchNo, channelMchNos)
                .eq(LlianpayDirectKeyConfig::getSandbox, sandbox)
                .list();
    }

    /// 根据通道商户号删除
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(LlianpayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(LlianpayDirectKeyConfig::getMerchantPrivateKey, null)
                .set(LlianpayDirectKeyConfig::getLlianpayPublicKey, null)
                .eq(LlianpayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
