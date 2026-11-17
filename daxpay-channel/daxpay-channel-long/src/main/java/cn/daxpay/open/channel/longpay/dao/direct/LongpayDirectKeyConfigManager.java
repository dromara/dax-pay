package cn.daxpay.open.channel.longpay.dao.direct;

import cn.daxpay.open.channel.longpay.entity.direct.LongpayDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 建行龙支付直连密钥配置
@Repository
public class LongpayDirectKeyConfigManager extends BaseManager<LongpayDirectKeyConfigMapper, LongpayDirectKeyConfig> {

    /// 根据通道商户号查询
    public Optional<LongpayDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(LongpayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号和沙箱标志查询(双环境并存)
    public Optional<LongpayDirectKeyConfig> findByChannelMchNoAndSandbox(String channelMchNo, boolean sandbox) {
        return lambdaQuery()
                .eq(LongpayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .eq(LongpayDirectKeyConfig::getSandbox, sandbox)
                .oneOpt();
    }

    /// 根据通道商户号集合和沙箱标志批量查询(双环境并存, 只读, 配置完整性检查用, 无懒建副作用)
    public List<LongpayDirectKeyConfig> listByChannelMchNosAndSandbox(Collection<String> channelMchNos, boolean sandbox) {
        return lambdaQuery()
                .in(LongpayDirectKeyConfig::getChannelMchNo, channelMchNos)
                .eq(LongpayDirectKeyConfig::getSandbox, sandbox)
                .list();
    }

    /// 根据通道商户号删除
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(LongpayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(LongpayDirectKeyConfig::getMerchantPublicKey, null)
                .set(LongpayDirectKeyConfig::getCcbPublicKey, null)
                .eq(LongpayDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
