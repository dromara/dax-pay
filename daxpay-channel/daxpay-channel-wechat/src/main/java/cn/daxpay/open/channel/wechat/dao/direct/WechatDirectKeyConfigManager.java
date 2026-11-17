package cn.daxpay.open.channel.wechat.dao.direct;

import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 微信直连密钥配置
///
/// 直连密钥配置数据访问管理器，提供按通道商户号查询和删除密钥配置的方法。
///
@Repository
public class WechatDirectKeyConfigManager extends BaseManager<WechatDirectKeyConfigMapper, WechatDirectKeyConfig> {

    /// 根据通道商户号查询密钥配置
    public Optional<WechatDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(WechatDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询密钥配置(只读, 配置完整性检查用, 无懒建副作用)
    public List<WechatDirectKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(WechatDirectKeyConfig::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 根据通道商户号删除密钥配置
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(WechatDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥/证书字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(WechatDirectKeyConfig::getApiKeyV3, null)
                .set(WechatDirectKeyConfig::getPublicKey, null)
                .set(WechatDirectKeyConfig::getPrivateKey, null)
                .set(WechatDirectKeyConfig::getPrivateCert, null)
                .eq(WechatDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
