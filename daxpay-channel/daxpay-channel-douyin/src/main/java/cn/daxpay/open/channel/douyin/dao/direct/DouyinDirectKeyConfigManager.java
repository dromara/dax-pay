package cn.daxpay.open.channel.douyin.dao.direct;

import cn.daxpay.open.channel.douyin.entity.direct.DouyinDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 抖音直连密钥配置
///
/// 直连密钥配置数据访问管理器，提供按通道商户号查询和删除密钥配置的方法。
///
@Repository
public class DouyinDirectKeyConfigManager extends BaseManager<DouyinDirectKeyConfigMapper, DouyinDirectKeyConfig> {

    /// 根据通道商户号查询密钥配置
    public Optional<DouyinDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(DouyinDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 根据通道商户号集合批量查询(只读, 配置完整性检查用, 无懒建副作用)
    public List<DouyinDirectKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(DouyinDirectKeyConfig::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 根据通道商户号删除密钥配置
    public void deleteByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .eq(DouyinDirectKeyConfig::getChannelMchNo, channelMchNo)
                .remove();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(DouyinDirectKeyConfig::getMerchantPrivateKey, null)
                .set(DouyinDirectKeyConfig::getEncryptKey, null)
                .eq(DouyinDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
